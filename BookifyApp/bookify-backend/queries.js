import {getConnection} from "./db.js";

const pool = await getConnection();
const result = await pool.request().query("SELECT * FROM Books")
console.log(result.recordset);

const result2 = await pool.request().query("SELECT * FROM UserBooks")
console.log(result2.recordset);