import express from "express";
import cors from "cors";
import { getConnection } from "./db.js";
import { verifyToken } from "./verifyToken.js";
import sql from "mssql";
import { createGroup, getUserGroups, sendMessage, getMessages,
    searchGroups, joinGroup, getGroupRequests, handleRequest,
    getGroupMembers, leaveGroup, removeMember, deleteGroup,
    getGroupsLocations, getGroupLocation, updateGroupLocation
 } from "./groupController.js";
import { generateBookSummary } from "./aiController.js";
import { getWeeklyRecommendations, getTopRatedBooks } from "./recommendationController.js";


const app = express();
app.use(cors());
app.use(express.json());

// ruta "/" — test
app.get("/", (req, res) => {
    res.send("Backend-ul Bookify merge! ");
});

// endpoint de test
app.get("/books", async (req, res) => {
    try {
        const pool = await getConnection();
        const result = await pool.request().query("SELECT TOP 10 * FROM Books");
        res.json(result.recordset);
    } catch (err) {
        console.error(err);
        res.status(500).json({ error: err.message });
    }
});

// =================================================================================================
//                                  ENDPOINTURI USER
// =================================================================================================
app.post("/users/init", verifyToken, async (req, res) => {
    try {
        const firebaseUid = req.firebaseUid;

        // extragem TOATE datele primite de la aplicația Android
        const {
            email,
            username,
            age,
            country,
            bio,
            photoUrl
        } = req.body;

        const pool = await getConnection();

        // verificăm dacă userul deja există în SQL
        const existing = await pool.request()
            .input("firebaseUid", firebaseUid)
            .query("SELECT Id FROM Users WHERE FirebaseUid = @firebaseUid");

        if (existing.recordset.length > 0) {
            return res.json({ sqlUserId: existing.recordset[0].Id });
        }

        // dacă nu există → îl inserăm cu toate câmpurile
        const insert = await pool.request()
            .input("firebaseUid", firebaseUid)
            .input("email", email)
            .input("username", username)
            .input("age", age)
            .input("country", country)
            .input("bio", bio)
            .input("photoUrl", photoUrl)
            .query(`
                INSERT INTO Users
                    (FirebaseUid, Email, Username, Age, Country, Bio, PhotoUrl, CreatedAt, LastLogin)
                OUTPUT INSERTED.Id
                VALUES
                    (@firebaseUid, @email, @username, @age, @country, @bio, @photoUrl, GETDATE(), GETDATE())
            `);

        res.json({ sqlUserId: insert.recordset[0].Id });

    } catch (err) {
        console.error("init error:", err);
        res.status(500).json({ error: "User init failed" });
    }
});


app.get("/users/:id", async (req, res) => {
    try {
        const pool = await getConnection();

        const result = await pool.request()
            .input("id", req.params.id)
            .query("SELECT * FROM Users WHERE Id = @id");

        if (result.recordset.length === 0) {
            return res.status(404).json({ error: "User not found" });
        }

        const u = result.recordset[0];

        // fac asta deoarece backend-ul meu returna toate aceste atribute cu litera mare
        // si eu am vrut sa le fac cu litere mici ca sa pastrez consistenta
        //variabilelor prin aplicatie
        // Vezi in BackendApi --> UserResponse
        res.json({
            id: u.Id,
            firebaseUid: u.FirebaseUid,
            email: u.Email,
            username: u.Username,
            age: u.Age,
            country: u.Country,
            bio: u.Bio,
            photoUrl: u.PhotoUrl
        });

    } catch (err) {
        console.error(err);
        res.status(500).json({ error: "Failed to fetch user" });
    }
});


app.put("/users/:id/update", async (req, res) => {
    try {
        const { username, bio, country, photoUrl } = req.body;
        const pool = await getConnection();

        await pool.request()
            .input("id", req.params.id)
            .input("username", username)
            .input("bio", bio)
            .input("country", country)
            .input("photoUrl", photoUrl)
            .query(`
                UPDATE Users
                SET Username = @username,
                    Bio = @bio,
                    Country = @country,
                    PhotoUrl = @photoUrl,
                    LastLogin = GETDATE()
                WHERE Id = @id
            `);

        res.json({ message: "Profile updated successfully" });

    } catch (err) {
        console.error(err);
        res.status(500).json({ error: "Profile update failed" });
    }
});

// endpoint user --> profil public vizibil din grup
app.get("/users/:id/public", async (req, res) => {
  try {
    const pool = await getConnection();

    const result = await pool.request()
      .input("id", req.params.id)
      .query(`
        SELECT Id, Username, Email, Bio, Country, PhotoUrl
        FROM Users
        WHERE Id = @id
      `);

    if (result.recordset.length === 0) {
      return res.status(404).json({ error: "User not found" });
    }

    const u = result.recordset[0];
    res.json({
      id: u.Id,
      username: u.Username,
      email : u.Email,
      bio: u.Bio,
      country: u.Country,
      photoUrl: u.PhotoUrl
    });
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: "Failed to fetch public user profile" });
  }
});


// =================================================================================================
//                                  ENDPOINTURI BOOK
// =================================================================================================
app.post("/books/addOrGet", async (req, res) => {
  try {
    let {
      openLibraryId,
      title,
      author,
      coverUrl,
      publishedYear,
      language
    } = req.body;

    if (!openLibraryId || !title) {
      return res.status(400).json({ error: "openLibraryId and title are required" });
    }

    // normalizează id-ul (acceptă și "/works/OL...W")
    openLibraryId = String(openLibraryId).trim();
    openLibraryId = openLibraryId.replace(/^\/works\//, ""); // "/works/OL82563W" -> "OL82563W"

    // optional: normalizează strings
    title = String(title).trim();
    author = author != null ? String(author).trim() : null;
    coverUrl = coverUrl != null ? String(coverUrl).trim() : null;
    language = language != null ? String(language).trim() : null;

    const pool = await getConnection();

    // MERGE atomic (nu mai ai race condition)
    const result = await pool.request()
      .input("openLibraryId", openLibraryId)
      .input("title", title)
      .input("author", author)
      .input("coverUrl", coverUrl)
      .input("publishedYear", publishedYear ?? null)
      .input("language", language)
      .query(`
        MERGE Books WITH (HOLDLOCK) AS target
        USING (SELECT @openLibraryId AS OpenLibraryId) AS src
        ON target.OpenLibraryId = src.OpenLibraryId

        WHEN MATCHED THEN
          UPDATE SET
            -- nu strica ce există; completează doar lipsurile
            CoverUrl = CASE
              WHEN (target.CoverUrl IS NULL OR LTRIM(RTRIM(target.CoverUrl)) = '')
                   AND @coverUrl IS NOT NULL AND LTRIM(RTRIM(@coverUrl)) <> ''
              THEN @coverUrl ELSE target.CoverUrl END,

            PublishedYear = CASE
              WHEN target.PublishedYear IS NULL AND @publishedYear IS NOT NULL
              THEN @publishedYear ELSE target.PublishedYear END,

            Language = CASE
              WHEN (target.Language IS NULL OR LTRIM(RTRIM(target.Language)) = '')
                   AND @language IS NOT NULL AND LTRIM(RTRIM(@language)) <> ''
              THEN @language ELSE target.Language END,

            -- title/author: poți decide dacă vrei să le updatezi sau nu
            Title = CASE
              WHEN (target.Title IS NULL OR LTRIM(RTRIM(target.Title)) = '') THEN @title
              ELSE target.Title
            END,
            Author = CASE
              WHEN (target.Author IS NULL OR LTRIM(RTRIM(target.Author)) = '') AND @author IS NOT NULL
              THEN @author ELSE target.Author END

        WHEN NOT MATCHED THEN
          INSERT (OpenLibraryId, Title, Author, CoverUrl, PublishedYear, Language)
          VALUES (@openLibraryId, @title, @author, @coverUrl, @publishedYear, @language)

        OUTPUT inserted.Id AS bookId;
      `);

    return res.json({ bookId: result.recordset[0].bookId });

  } catch (err) {
    console.error("addOrGet error:", err);

    // dacă ai UNIQUE index și totuși se lovește de concurență:
    if (err?.number === 2627 || err?.number === 2601) {
      try {
        const pool = await getConnection();
        const existing = await pool.request()
          .input("openLibraryId", String(req.body.openLibraryId).replace(/^\/works\//, "").trim())
          .query(`SELECT Id AS bookId FROM Books WHERE OpenLibraryId = @openLibraryId`);
        if (existing.recordset.length > 0) {
          return res.json({ bookId: existing.recordset[0].bookId });
        }
      } catch (e2) {
        console.error("duplicate recover failed:", e2);
      }
    }

    return res.status(500).json({ error: "Failed to add/get book" });
  }
});



app.get("/books/:id", async (req, res) => {
    try {
        const pool = await getConnection();

        const result = await pool.request()
            .input("id", req.params.id)
            .query("SELECT * FROM Books WHERE Id = @id");

        if (result.recordset.length === 0) {
            return res.status(404).json({ error: "Book not found" });
        }

        res.json(result.recordset[0]);

    } catch (err) {
        console.error(err);
        res.status(500).json({ error: "Failed to fetch book" });
    }
});


// =================================================================================================
//                                  ENDPOINTURI USERBOOKS
// =================================================================================================
app.get("/userbooks/details/:userId/:bookId", async (req, res) => {
    try {
        const pool = await getConnection();

        const result = await pool.request()
            .input("userId", req.params.userId)
            .input("bookId", req.params.bookId)
            .query("SELECT * FROM UserBooks WHERE BookId = @bookId AND UserId = @userId");

        console.log(result)

        if (result.recordset.length === 0) {
            return res.status(404).json({ error: "Book not found" });
        }

        res.json({userBooks: result.recordset[0]});

    } catch (err) {
        console.error(err);
        res.status(500).json({ error: "Failed to fetch book" });
    }
});


// Leagă userul de carte → adaugă în biblioteca lui
app.post("/userbooks/add", async (req, res) => {
    try {
        const { userId, bookId, status } = req.body;
        const pool = await getConnection();

        // 1. vezi dacă există deja combinația user + book
        const existing = await pool.request()
            .input("userId", userId)
            .input("bookId", bookId)
            .query(`
                SELECT * FROM UserBooks
                WHERE UserId = @userId AND BookId = @bookId
            `);

        if (existing.recordset.length > 0) {
            // 2a. dacă există deja, doar updatăm status + updatedAt
            await pool.request()
                .input("userId", userId)
                .input("bookId", bookId)
                .input("status", status)
                .query(`
                    UPDATE UserBooks
                    SET Status = @status,
                        UpdatedAt = GETDATE()
                    WHERE UserId = @userId AND BookId = @bookId
                `);

            return res.json({ message: "Book already in library, status updated" });
        }

        // 2b. dacă NU există, inserează
        await pool.request()
            .input("userId", userId)
            .input("bookId", bookId)
            .input("status", status)
            .query(`
                INSERT INTO UserBooks (UserId, BookId, Status, AddedAt)
                VALUES (@userId, @bookId, @status, GETDATE())
            `);

        res.json({ message: "Book added to user library" });

    } catch (err) {
        console.error(err);
        res.status(500).json({ error: "Failed to add book to user library" });
    }
});


app.post("/userbooks/remove", async (req, res) => {
    try {
        const { userId, bookId } = req.body;
        const pool = await getConnection();

        // 1. verificăm dacă userul are această carte în librărie
        const existing = await pool.request()
            .input("userId", userId)
            .input("bookId", bookId)
            .query(`
                SELECT * FROM UserBooks
                WHERE UserId = @userId AND BookId = @bookId
            `);

        if (existing.recordset.length === 0) {
            // 2a. dacă nu există combinația → nu putem șterge
            return res.json({ message: "Book not found in user library" });
        }

        // 2b. dacă există → ștergem cartea din UserBooks
        await pool.request()
            .input("userId", userId)
            .input("bookId", bookId)
            .query(`
                DELETE FROM UserBooks
                WHERE UserId = @userId AND BookId = @bookId
            `);

        res.json({ message: "Book removed from user library" });

    } catch (err) {
        console.error(err);
        res.status(500).json({ error: "Failed to remove book from user library" });
    }
});


// Actualizează detalii despre carte
app.put("/userbooks/update", async (req, res) => {

    const {
        userId,
        bookId,
        status,
        rating,
        notes,
        currentPage,
        privacy
    } = req.body;

    const pool = await getConnection();

    await pool.request()
        .input("userId", userId)
        .input("bookId", bookId)
        .input("status", status)
        .input("rating", rating)
        .input("notes", notes)
        .input("currentPage", currentPage)
        .input("privacy", privacy)
        .query(`
            UPDATE UserBooks
            SET Status = @status,
                Rating = @rating,
                Notes = @notes,
                CurrentPage = @currentPage,
                Privacy = @privacy,
                UpdatedAt = GETDATE()
            WHERE UserId = @userId AND BookId = @bookId
        `);

    return res.json({ message: "Succesfully updated!" });

});


// Biblioteca unui user
app.get("/userbooks/:userId", async (req, res) => {
    try {
        const pool = await getConnection();

        const result = await pool.request()
            .input("userId", req.params.userId)
            .query(`
                SELECT UB.*, B.*
                FROM UserBooks UB
                JOIN Books B ON UB.BookId = B.Id
                WHERE UB.UserId = @userId
            `);

        res.json(result.recordset);

    } catch (err) {
        console.error(err);
        res.status(500).json({ error: "Failed to fetch user library" });
    }
});


// Biblioteca unui user accesat din grup
app.get("/users/:userId/public-books", async (req, res) => {
  try {
    const { userId } = req.params;
    const status = req.query.status || "ALL";

    const pool = await getConnection();
    const result = await pool.request()
      .input("userId", sql.Int, userId)
      .input("status", sql.NVarChar, status)
      .query(`
        SELECT
          B.Id AS bookId,
          B.Title AS title,
          B.Author AS author,
          UB.Status AS status
        FROM UserBooks UB
        JOIN Books B ON UB.BookId = B.Id
        WHERE UB.UserId = @userId
          AND UB.Privacy = 'public'
          AND (@status = 'ALL' OR UB.Status = @status)
        ORDER BY ISNULL(UB.UpdatedAt, UB.AddedAt) DESC
      `);

    res.json(result.recordset);
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: "Failed to fetch public books" });
  }
});

// =================================================================================================
//                                  ENDPOINTURI GROUPS
// =================================================================================================
// 1. Creeaza grup
app.post("/groups/create", createGroup);
// 2. Vezi grupurile mele
app.get("/groups/user/:userId", getUserGroups);
// 3. Trimite mesaj
app.post("/groups/message/send", sendMessage);
// 4. Vezi mesajele dintr-un grup
app.get("/groups/:groupId/messages", getMessages);
// 5.
// Cautare grupuri (GET cu query params)
app.get("/groups/search", searchGroups);
//6.
// Trimite cerere (POST)
app.post("/groups/join", joinGroup);
//7.
// Admin: Vezi cereri (GET)
app.get("/groups/:groupId/requests", getGroupRequests);
//8.
// Admin: Aproba/Respinge (POST)
app.post("/groups/requests/handle", handleRequest);
//9.
// Vezi membri grup (GET)
app.get("/groups/:groupId/members", getGroupMembers);
//10.
// Iesi din grup (Leave)
app.post("/groups/leave", leaveGroup);
//11.
// Elimina membru (Kick)
app.post("/groups/remove", removeMember);
//12.
// Sterge grup (Delete)
app.delete("/groups/:groupId", deleteGroup);



// =============================== Groups' locations

app.get("/groups/locations", verifyToken, getGroupsLocations);

app.get("/groups/:groupId/location", verifyToken, getGroupLocation);

app.put("/groups/:groupId/update-location", verifyToken, updateGroupLocation);



// =================================================================================================
//                                  ENDPOINTURI AI
// =================================================================================================
app.post("/ai/summary", generateBookSummary);


// =================================================================================================
//                                  ENDPOINTURI RECOMMANDATIONS
// =================================================================================================
app.get("/recommendations/weekly", verifyToken, getWeeklyRecommendations);

app.get("/recommendations/top-rated", verifyToken, getTopRatedBooks);

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
    console.log(`Server is running on port ${PORT}`);
}); //Pentru render


// --> ce era inainte:
// const PORT = 3000;
// app.listen(PORT, () => {
//     console.log(`Bookify backend running on http://localhost:${PORT}`);
// });
