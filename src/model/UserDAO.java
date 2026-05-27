package model;

import java.sql.ResultSet;

public class UserDAO {
    public boolean authenticate(String username, String password) throws Exception {
        String sql = "SELECT user_id FROM user WHERE user_username = ? AND user_password = ?";
        try (ResultSet resultSet = MySql.query(sql, username, password)) {
            return resultSet.next();
        }
    }
}
