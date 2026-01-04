import sql from "mssql";

const config = {
  // Aici citim din setarile Render, nu mai scriem direct în cod
  user: process.env.DB_USER,
  password: process.env.DB_PASSWORD,
  server: process.env.DB_SERVER,
  database: process.env.DB_DATABASE,
  options: {
    encrypt: true,
    trustServerCertificate: false
  }
};

export async function getConnection() {
  const pool = await sql.connect(config);
  return pool;
}