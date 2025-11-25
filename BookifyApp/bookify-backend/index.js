// index.js
import express from "express";
import cors from "cors";
import { getConnection } from "./db.js";

const app = express();
app.use(cors());
app.use(express.json());

// ruta "/" — test
app.get("/", (req, res) => {
    res.send("Backend-ul Bookify merge! 🔥");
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

const PORT = 3000;
app.listen(PORT, () => {
    console.log(`Bookify backend running on http://localhost:${PORT}`);
});
