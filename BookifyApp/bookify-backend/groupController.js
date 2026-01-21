import sql from 'mssql';

export const createGroup = async (req, res) => {
    const { groupName, topic, adminUserId } = req.body;

    try {
        const pool = await sql.connect();
        const result = await pool.request()
            .input('GroupName', sql.NVarChar, groupName)
            .input('Topic', sql.NVarChar, topic)
            .input('AdminUserId', sql.Int, adminUserId)
            .query(`
                INSERT INTO Groups (GroupName, Topic, AdminUserId) 
                OUTPUT INSERTED.Id  -- Aici luam noul ID generat
                VALUES (@GroupName, @Topic, @AdminUserId)
            `);
        
        const newGroupId = result.recordset[0].Id;

        await pool.request()
            .input('GroupId', sql.Int, newGroupId)
            .input('UserId', sql.Int, adminUserId)
            .query('INSERT INTO GroupMembers (GroupId, UserId) VALUES (@GroupId, @UserId)');

        res.status(201).json({ message: 'Group created', groupId: newGroupId });
    } catch (err) {
        console.error("Group error:", err);
        res.status(500).send('Server Error');
    }
};


export const getUserGroups = async (req, res) => {
    const { userId } = req.params;
    try {
        const pool = await sql.connect();
        const result = await pool.request()
            .input('UserId', sql.Int, userId)
            .query(`
                SELECT g.Id as GroupId, g.GroupName, g.Topic, g.AdminUserId 
                FROM Groups g
                JOIN GroupMembers gm ON g.Id = gm.GroupId
                WHERE gm.UserId = @UserId
            `);
        res.json(result.recordset);
    } catch (err) {
        res.status(500).send(err.message);
    }
};


export const sendMessage = async (req, res) => {
    const { groupId, userId, content } = req.body;
    try {
        const pool = await sql.connect();
        await pool.request()
            .input('GroupId', sql.Int, groupId)
            .input('UserId', sql.Int, userId)
            .input('Content', sql.NVarChar, content)
            .query('INSERT INTO Messages (GroupId, UserId, Content) VALUES (@GroupId, @UserId, @Content)');
        
        res.status(201).json({ message: 'Sent' });
    } catch (err) {
        res.status(500).send(err.message);
    }
};


export const getMessages = async (req, res) => {
    const { groupId } = req.params;
    try {
        const pool = await sql.connect();
        const result = await pool.request()
            .input('GroupId', sql.Int, groupId)
            .query(`
                SELECT m.Id as MessageId, m.Content, m.SentAt, m.UserId, u.Email as SenderName
                FROM Messages m
                JOIN Users u ON m.UserId = u.Id  -- Legatura cu Users pe Id
                WHERE m.GroupId = @GroupId
                ORDER BY m.SentAt ASC
            `);
        
        res.json(result.recordset);
    } catch (err) {
        res.status(500).send(err.message);
    }
};



export const searchGroups = async (req, res) => {
    const { query, userId } = req.query; // Primim textul cautat si ID-ul userului
    try {
        const pool = await sql.connect();
        const result = await pool.request()
            .input('SearchText', sql.NVarChar, `%${query}%`)
            .input('UserId', sql.Int, userId)
            .query(`
                SELECT g.Id as GroupId, g.GroupName, g.Topic,
                -- Verificam daca am trimis deja cerere
                (SELECT TOP 1 Status FROM GroupRequests WHERE GroupId = g.Id AND UserId = @UserId) as RequestStatus
                FROM Groups g
                WHERE g.GroupName LIKE @SearchText
                AND g.Id NOT IN (SELECT GroupId FROM GroupMembers WHERE UserId = @UserId) -- Excludem grupurile unde sunt deja membru
            `);
        res.json(result.recordset);
    } catch (err) {
        res.status(500).send(err.message);
    }
};


export const joinGroup = async (req, res) => {
    const { groupId, userId } = req.body;
    try {
        const pool = await sql.connect();
        
        //Verificam daca exista deja o cerere si ce status are
        const check = await pool.request()
            .input('GroupId', sql.Int, groupId)
            .input('UserId', sql.Int, userId)
            .query("SELECT Id, Status FROM GroupRequests WHERE GroupId = @GroupId AND UserId = @UserId");
            
        if(check.recordset.length > 0) {
            const existingRequest = check.recordset[0];

            // Caz A: E deja in asteptare
            if (existingRequest.Status === 'Pending') {
                return res.status(400).send("Request already pending");
            }
            
            // Caz B: A fost respins anterior -> Il "reinviem" (Update la Pending)
            if (existingRequest.Status === 'Rejected') {
                await pool.request()
                    .input('RequestId', sql.Int, existingRequest.Id)
                    .query("UPDATE GroupRequests SET Status = 'Pending', RequestDate = GETDATE() WHERE Id = @RequestId");
                
                return res.json({ message: "Request resent successfully" });
            }
        }

        // 2. Daca nu exista deloc, inseram una noua
        await pool.request()
            .input('GroupId', sql.Int, groupId)
            .input('UserId', sql.Int, userId)
            .query("INSERT INTO GroupRequests (GroupId, UserId) VALUES (@GroupId, @UserId)");

        res.json({ message: "Request sent" });
    } catch (err) {
        res.status(500).send(err.message);
    }
};


export const getGroupRequests = async (req, res) => {
    const { groupId } = req.params;
    try {
        const pool = await sql.connect();
        const result = await pool.request()
            .input('GroupId', sql.Int, groupId)
            .query(`
                SELECT r.Id as RequestId, r.UserId, u.Email as Username, r.RequestDate
                FROM GroupRequests r
                JOIN Users u ON r.UserId = u.Id
                WHERE r.GroupId = @GroupId AND r.Status = 'Pending'
            `);
        res.json(result.recordset);
    } catch (err) {
        res.status(500).send(err.message);
    }
};


export const handleRequest = async (req, res) => {
    const { requestId, status, groupId, userId } = req.body; // status = 'Approved' sau 'Rejected'
    
    try {
        const pool = await sql.connect();

        // Update status in Requests table
        await pool.request()
            .input('RequestId', sql.Int, requestId)
            .input('Status', sql.NVarChar, status)
            .query("UPDATE GroupRequests SET Status = @Status WHERE Id = @RequestId");

        // Daca e Approved, il bagam in GroupMembers
        if (status === 'Approved') {
            await pool.request()
                .input('GroupId', sql.Int, groupId)
                .input('UserId', sql.Int, userId)
                .query("INSERT INTO GroupMembers (GroupId, UserId) VALUES (@GroupId, @UserId)");
        }

        res.json({ message: "Processed" });
    } catch (err) {
        res.status(500).send(err.message);
    }
};





export const getGroupMembers = async (req, res) => {
    const { groupId } = req.params;
    try {
        const pool = await sql.connect();
        const result = await pool.request()
            .input('GroupId', sql.Int, groupId)
            .query(`
                SELECT u.Id as UserId, 
                       u.Email,      
                       u.Username, 
                       gm.JoinedAt
                FROM Users u
                JOIN GroupMembers gm ON u.Id = gm.UserId
                WHERE gm.GroupId = @GroupId
            `);
        res.json(result.recordset);
    } catch (err) {
        res.status(500).send(err.message);
    }
};



export const leaveGroup = async (req, res) => {
    const { groupId, userId } = req.body; 
    try {
        const pool = await sql.connect();

        //Aflam cine este adminul grupului
        const groupResult = await pool.request()
            .input('GroupId', sql.Int, groupId)
            .query("SELECT AdminUserId FROM Groups WHERE Id = @GroupId");

        if (groupResult.recordset.length === 0) {
            return res.status(404).send("Group not found");
        }

        const adminId = groupResult.recordset[0].AdminUserId;

        // PROTECTIE: Daca Adminul incearca sa plece, dam eroare
        if (adminId == userId) {
            return res.status(400).send("Admin cannot leave the group.");
        }

        // Daca nu e admin, il stergem
        await pool.request()
            .input('GroupId', sql.Int, groupId)
            .input('UserId', sql.Int, userId)
            .query("DELETE FROM GroupMembers WHERE GroupId = @GroupId AND UserId = @UserId");

        await pool.request()
            .input('GroupId', sql.Int, groupId)
            .input('UserId', sql.Int, userId)
            .query("DELETE FROM GroupRequests WHERE GroupId = @GroupId AND UserId = @UserId");

        res.json({ message: "Left group" });
    } catch (err) {
        res.status(500).send(err.message);
    }
};


export const removeMember = async (req, res) => {
    const { groupId, userIdToRemove } = req.body;
    try {
        const pool = await sql.connect();
        await pool.request()
            .input('GroupId', sql.Int, groupId)
            .input('UserId', sql.Int, userIdToRemove)
            .query("DELETE FROM GroupMembers WHERE GroupId = @GroupId AND UserId = @UserId");


        await pool.request()
            .input('GroupId', sql.Int, groupId)
            .input('UserId', sql.Int, userIdToRemove)
            .query("DELETE FROM GroupRequests WHERE GroupId = @GroupId AND UserId = @UserId");
        res.json({ message: "Member removed" });
        
    } catch (err) {
        res.status(500).send(err.message);
    }
};


export const deleteGroup = async (req, res) => {
    const { groupId } = req.params;
    try {
        const pool = await sql.connect();
        const transaction = new sql.Transaction(pool);
        await transaction.begin();
        try {
            const request = new sql.Request(transaction);
            request.input('GroupId', sql.Int, groupId);
            await request.query("DELETE FROM Messages WHERE GroupId = @GroupId");
            await request.query("DELETE FROM GroupMembers WHERE GroupId = @GroupId");
            await request.query("DELETE FROM GroupRequests WHERE GroupId = @GroupId");
            await request.query("DELETE FROM Groups WHERE Id = @GroupId");
            await transaction.commit();
            res.json({ message: "Group deleted" });
        } catch (err) {
            await transaction.rollback();
            throw err;
        }
    } catch (err) {
        res.status(500).send(err.message);
    }
};



export const getGroupsLocations = async (req, res) => {

    console.log("Fetching groups' locations...");

    try {
        const pool = await sql.connect();

        console.log("Connected to database, executing query...");

        const result = await pool.request()
            .query(`
                SELECT g.GroupName, g.Location.Lat AS Latitude, g.Location.Long AS Longitude
                FROM Groups g
                WHERE g.Location IS NOT NULL
            `);

        console.log("Query executed successfully, sending response...");

        res.json(result.recordset);

        console.log("Response sent.");

    } catch (err) {
        res.status(500).send(err.message);
    }

}


export const updateGroupLocation = async (req, res) => {

    const { groupId } = req.params;
    const { userId, latitude, longitude } = req.body;

    console.log(`Updating location for group ${groupId} by user ${userId} to (${latitude}, ${longitude})`);

    try {

        const pool = await sql.connect();

        console.log("Connected to database, executing query...");

        const isAdmin = await pool.request()
            .input('GroupId', sql.Int, groupId)
            .input('UserId', sql.Int, userId)
            .query('SELECT COUNT(*) AS IsAdmin FROM Groups WHERE Id = @GroupId AND AdminUserId = @UserId');

        if(isAdmin.recordset[0].IsAdmin === 0) {
            return res.status(403).send("Only group admin can update location.");
        }

        await pool.request()
            .input('GroupId', sql.Int, groupId)
            .input('Latitude', sql.Float, latitude)
            .input('Longitude', sql.Float, longitude)
            .query(`
                UPDATE Groups
                SET Location = geography::Point(@Latitude, @Longitude, 4326)
                WHERE Id = @GroupId
            `);

        res.json({ message: "Location updated successfully" });

    } catch (err) {
        res.status(500).send(err.message);
    }

};

export const getGroupLocation = async (req, res) => {
    const { groupId } = req.params;

    try {
        const pool = await sql.connect();
        const result = await pool.request()
            .input('GroupId', sql.Int, groupId)
            .query(`
                SELECT
                    Location.Lat AS Latitude,
                    Location.Long AS Longitude
                FROM Groups
                WHERE Id = @GroupId
            `);

        res.json(result.recordset[0]);
    } catch (err) {
        res.status(500).send(err.message);
    }
};