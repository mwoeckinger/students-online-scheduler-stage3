package repository.impl;

import model.User;
import repository.UserData;

import java.sql.*;

/**
 * JDBC implementation of UserData, using java.sql.DriverManager for connections.
 */
public class JdbcUserData implements UserData, AutoCloseable {

    private Connection connection;
    private final String connectionString;
    private final String userName;
    private final String password;

    public JdbcUserData(String connectionString) {
        this(connectionString, null, null);
    }

    public JdbcUserData(String connectionString,
                        String userName,
                        String password) {
        this.connectionString = connectionString;
        this.userName = userName;
        this.password = password;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(connectionString, userName, password);
            }
            return connection;
        } catch (SQLException ex) {
            throw new DataAccessException("Cannot establish connection: " + ex.getMessage(), ex);
        }
    }

    @Override
    public User getUserWithCredentials(String username, String password) {
        String sql = "SELECT username, email, password, first_name, last_name FROM `User` WHERE username = ? AND password = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    );
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Error fetching user with credentials: " + ex.getMessage(), ex);
        }
    }

    @Override
    public User getUserInfoByName(String username) {
        String sql = "SELECT username, email, first_name, last_name FROM `User` WHERE username = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    );
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Error fetching user info by name: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void createUser(User user) {
        String sql = "INSERT INTO `User` (username, email, password, first_name, last_name) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getFirstName());
            ps.setString(5, user.getLastName());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Error creating user: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean userNameExists(String username) {
        String sql = "SELECT 1 FROM `User` WHERE username = ? LIMIT 1";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Error checking username exists: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean emailExists(String email) {
        String sql = "SELECT 1 FROM `User` WHERE email = ? LIMIT 1";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Error checking email exists: " + ex.getMessage(), ex);
        }
    }

    @Override
    public User getUserInfoByMail(String email) {
        String sql = "SELECT username, email, first_name, last_name FROM `User` WHERE email = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    );
                }
                return null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Error fetching user by email: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Error closing connection: " + ex.getMessage(), ex);
        } finally {
            connection = null;
        }
    }
}
