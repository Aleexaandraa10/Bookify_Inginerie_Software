import { getConnection } from "./db.js";
import sql from "mssql";

export const getWeeklyRecommendations = async (req, res) => {
  try {
    const firebaseUid = req.firebaseUid; // setat de verifyToken
    const limit = Math.min(parseInt(req.query.limit || "10", 10), 30);
    const groupId = req.query.groupId ? parseInt(req.query.groupId, 10) : null;

    const pool = await getConnection();

    // 1) FirebaseUid -> Users.Id
    const userResult = await pool.request()
      .input("firebaseUid", sql.NVarChar, firebaseUid)
      .query(`SELECT Id FROM Users WHERE FirebaseUid = @firebaseUid`);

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
    const membersReq = pool.request()
      .input("userId", sql.Int, userId);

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
    //    - cărți populare la membri (din UserBooks)
    //    - exclude cărțile pe care userul le are deja
    //    - score = memberCount + recentBoost (recent = în ultimele 30 zile)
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
                WHEN ub.UpdatedAt >= DATEADD(day, -30, GETDATE())
                THEN 1 ELSE 0
              END) AS recentBoost
        FROM UserBooks ub
        WHERE ub.UserId IN (${membersIn})
        GROUP BY ub.BookId
      ),
      myBooks AS (
        SELECT BookId
        FROM UserBooks
        WHERE UserId = @userId
      ),
      ranked AS (
        SELECT
          mb.BookId,
          mb.memberCount,
          mb.recentBoost,
          CAST((1.0 * mb.memberCount + 1.0 * mb.recentBoost) AS FLOAT) AS score
        FROM memberBooks mb
        LEFT JOIN myBooks me ON me.BookId = mb.BookId
        WHERE me.BookId IS NULL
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
        r.recentBoost
      FROM ranked r
      JOIN Books b ON b.Id = r.BookId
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
      reason:
        row.memberCount >= 3 ? "Loved by multiple members in your group"
        : row.recentBoost ? "Trending in your group"
        : "Popular in your group"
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
