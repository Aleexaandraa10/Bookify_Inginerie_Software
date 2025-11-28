// middleware de securitate care verifică
// dacă token-ul trimis de aplicația voastră provine într-adevăr din Firebase Authentication.

import admin from "firebase-admin";
import fs from "fs";

const serviceAccount = JSON.parse(
    fs.readFileSync("./serviceAccountKey.json", "utf8")
);

admin.initializeApp({
    credential: admin.credential.cert(serviceAccount),
});

export async function verifyToken(req, res, next) {
    try {
        const authHeader = req.headers.authorization;

        if (!authHeader) {
            return res.status(401).json({ error: "Missing Authorization header" });
        }

        const token = authHeader.split(" ")[1];
        const decoded = await admin.auth().verifyIdToken(token);

        req.firebaseUid = decoded.uid;
        next();
    } catch (error) {
        console.error("Token validation error:", error);
        return res.status(401).json({ error: "Invalid or expired token" });
    }
}
