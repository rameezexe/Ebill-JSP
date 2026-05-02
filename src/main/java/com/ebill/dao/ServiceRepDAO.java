package com.ebill.dao;

import com.ebill.model.ServiceRep;
import com.ebill.util.DBConnection;
import java.sql.*;

public class ServiceRepDAO {

    public ServiceRep authenticate(String userId, String password) throws SQLException {
        String sql = "SELECT * FROM SERVICE_REP WHERE USER_ID = ? AND PASSWORD = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement p = conn.prepareStatement(sql);
        p.setString(1, userId);
        p.setString(2, password);
        ResultSet rs = p.executeQuery();
        ServiceRep rep = null;
        if (rs.next()) {
            rep = new ServiceRep();
            rep.setRepId(rs.getInt("REP_ID"));
            rep.setRepName(rs.getString("REP_NAME"));
            rep.setUserId(rs.getString("USER_ID"));
        }
        rs.close(); p.close();
        return rep;
    }
}
