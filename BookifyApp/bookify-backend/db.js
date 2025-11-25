// db.js
import sql from "mssql";

const config = {
  user: "echipa",
  password: "Bookify1*",              // parola dată de coleg
  server: "bookifyserver.database.windows.net",
  database: "bookifybase",
  options: {
    encrypt: true,                    // necesar pentru Azure SQL
    trustServerCertificate: false
  }
};

export async function getConnection() {
  const pool = await sql.connect(config);
  return pool;
}
