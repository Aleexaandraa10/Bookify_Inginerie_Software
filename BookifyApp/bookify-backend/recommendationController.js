import { getConnection } from "./db.js";
import sql from "mssql";

export const getWeeklyRecommendations = async (req, res) => {
  try {
    const firebaseUid = req.firebaseUid; // setat de verifyToken
    const limit = Math.min(parseInt(req.query.limit || "5", 10), 30);
    const groupId = req.query.groupId ? parseInt(req.query.groupId, 10) : null;

    const pool = await getConnection();

    // 1) FirebaseUid -> Users.Id
    const userResult = await pool.request()
      .input("firebaseUid", sql.NVarChar, firebaseUid)
      .query(`SELECT TOP 1 Id FROM Users WHERE FirebaseUid = @firebaseUid`);

    if (userResult.recordset.length === 0) {
      return res.status(404).json({ error: "User not found in SQL" });
    }

    const userId = userResult.recordset[0].Id;

    // 2) Grupuri target: dacă nu dai groupId, luăm toate grupurile userului
    let targetGroupIds = [];
    if (groupId) {
      targetGroupIds = [groupId];
    } else {
      const groupsRes = await pool.request()
        .input("userId", sql.Int, userId)
        .query(`
          SELECT DISTINCT GroupId
          FROM GroupMembers
          WHERE UserId = @userId
        `);

      targetGroupIds = groupsRes.recordset.map(r => r.GroupId);
    }

    if (targetGroupIds.length === 0) {
      return res.json({
        generatedAt: new Date().toISOString(),
        groupId,
        items: []
      });
    }

    // 3) Membrii din grupurile target (fără user)
    const membersReq = pool.request().input("userId", sql.Int, userId);

    targetGroupIds.forEach((gid, idx) => {
      membersReq.input(`g${idx}`, sql.Int, gid);
    });

    const groupsIn = targetGroupIds.map((_, idx) => `@g${idx}`).join(",");

    const membersRes = await membersReq.query(`
      SELECT DISTINCT UserId
      FROM GroupMembers
      WHERE GroupId IN (${groupsIn})
        AND UserId <> @userId
    `);

    const memberIds = membersRes.recordset.map(r => r.UserId);

    if (memberIds.length === 0) {
      return res.json({
        generatedAt: new Date().toISOString(),
        groupId,
        items: []
      });
    }

    // 4) Recomandări:
    //    - cărți populare la membri
    //    - EXCLUDE cărțile pe care userul le are deja (după OpenLibraryId, nu BookId!)
    //    - sourceUsername = un membru (cel mai recent UpdatedAt/AddedAt)
    const recReq = pool.request()
      .input("userId", sql.Int, userId)
      .input("limit", sql.Int, limit);

    memberIds.forEach((mid, idx) => {
      recReq.input(`m${idx}`, sql.Int, mid);
    });

    const membersIn = memberIds.map((_, idx) => `@m${idx}`).join(",");

    const recs = await recReq.query(`
      WITH memberBooks AS (
        SELECT
          ub.BookId,
          COUNT(DISTINCT ub.UserId) AS memberCount,
          MAX(CASE
                WHEN ISNULL(ub.UpdatedAt, ub.AddedAt) >= DATEADD(day, -30, GETDATE())
                THEN 1 ELSE 0
              END) AS recentBoost
        FROM UserBooks ub
        WHERE ub.UserId IN (${membersIn})
        GROUP BY ub.BookId
      ),
      -- toate OpenLibraryId-urile pe care userul le are deja
      myWorks AS (
        SELECT DISTINCT b.OpenLibraryId
        FROM UserBooks ub
        JOIN Books b ON b.Id = ub.BookId
        WHERE ub.UserId = @userId
      ),
      ranked AS (
        SELECT
          mb.BookId,
          mb.memberCount,
          mb.recentBoost,
          CAST((1.0 * mb.memberCount + 1.0 * mb.recentBoost) AS FLOAT) AS score
        FROM memberBooks mb
        JOIN Books b ON b.Id = mb.BookId
        LEFT JOIN myWorks mw ON mw.OpenLibraryId = b.OpenLibraryId
        WHERE mw.OpenLibraryId IS NULL
      ),
      sourcePick AS (
        SELECT
          ub.BookId,
          ub.UserId,
          ROW_NUMBER() OVER (
            PARTITION BY ub.BookId
            ORDER BY ISNULL(ub.UpdatedAt, ub.AddedAt) DESC
          ) AS rn
        FROM UserBooks ub
        WHERE ub.UserId IN (${membersIn})
          AND ub.UserId <> @userId   -- safety: nu poate fi chiar userul curent
      )
      SELECT TOP (@limit)
        b.Id AS bookId,
        b.OpenLibraryId AS openLibraryId,
        b.Title AS title,
        b.Author AS author,
        b.CoverUrl AS coverUrl,
        b.PublishedYear AS publishedYear,
        b.Language AS language,
        r.score,
        r.memberCount,
        r.recentBoost,
        u.Id AS sourceUserId,
        u.Username AS sourceUsername
      FROM ranked r
      JOIN Books b ON b.Id = r.BookId
      LEFT JOIN sourcePick sp ON sp.BookId = r.BookId AND sp.rn = 1
      LEFT JOIN Users u ON u.Id = sp.UserId
      ORDER BY r.score DESC, r.memberCount DESC, b.Title ASC
    `);

    const items = recs.recordset.map(row => ({
      bookId: row.bookId,
      openLibraryId: row.openLibraryId,
      title: row.title,
      author: row.author,
      coverUrl: row.coverUrl,
      publishedYear: row.publishedYear,
      language: row.language,
      score: Number(row.score),
      sourceUserId: row.sourceUserId ?? null,
      sourceUsername: row.sourceUsername ?? null,
      reason: row.sourceUsername ? `From @${row.sourceUsername}` : "From your group"
    }));

    return res.json({
      generatedAt: new Date().toISOString(),
      groupId,
      items
    });

  } catch (err) {
    console.error("weekly recommendations error:", err);
    return res.status(500).json({ error: "Failed to generate recommendations" });
  }
};




export const getTopRatedBooks = async (req, res) => {
  try{

    const firebaseUid = req.firebaseUid; // setat de verifyToken
    const limit = Math.min(parseInt(req.query.limit || "5", 10), 30);

    const pool = await getConnection();

    // 1) FirebaseUid -> Users.Id
    const userResult = await pool.request()
      .input("firebaseUid", sql.NVarChar, firebaseUid)
      .query(`SELECT TOP 1 Id FROM Users WHERE FirebaseUid = @firebaseUid`);

    if (userResult.recordset.length === 0) {
      return res.status(404).json({ error: "User not found in SQL" });
    }

    const userId = userResult.recordset[0].Id;

    const recReq = pool.request()
      .input("userId", sql.Int, userId)
      .input("limit", sql.Int, limit);

    const recs = await recReq.query(`
      WITH GlobalRatings AS (
        SELECT
            ur.BookId,
            AVG(CAST(ur.Rating AS FLOAT)) AS avgRating,
            COUNT(ur.BookId) AS ratingCount
        FROM UserBooks ur
        WHERE ur.Rating IS NOT NULL AND ur.Rating > 0
        GROUP BY ur.BookId
      ),
      myWorks AS (
        SELECT DISTINCT b.OpenLibraryId
        FROM UserBooks ub
        JOIN Books b ON b.Id = ub.BookId
        WHERE ub.UserId = @userId
      )
      SELECT TOP (@limit)
        b.Id AS bookId,
        b.OpenLibraryId AS openLibraryId,
        b.Title AS title,
        b.Author AS author,
        b.CoverUrl AS coverUrl,
        b.PublishedYear AS publishedYear,
        b.Language AS language,
        gr.avgRating AS score,
        gr.ratingCount AS memberCount,
        CASE WHEN mw.OpenLibraryId IS NULL THEN 0 ELSE 1 END AS isInMyLibrary
      FROM GlobalRatings gr
      JOIN Books b ON b.Id = gr.BookId
      LEFT JOIN myWorks mw ON mw.OpenLibraryId = b.OpenLibraryId
      ORDER BY gr.avgRating DESC, gr.ratingCount DESC;
    `);

    // 3) Maparea rezultatelor
    const items = recs.recordset.map(row => ({
      bookId: row.bookId,
      openLibraryId: row.openLibraryId,
      title: row.title,
      author: row.author,
      coverUrl: row.coverUrl,
      publishedYear: row.publishedYear,
      language: row.language,
      score: Number(row.score).toFixed(2),
      isInMyLibrary: row.isInMyLibrary === 1,

      reason: "Global Top Rated"
    }));

    return res.json({
      generatedAt: new Date().toISOString(),
      items
    });

  } catch (err) {
    console.error("weekly recommendations error:", err);
    return res.status(500).json({ error: "Failed to generate recommendations" });
  }
};

