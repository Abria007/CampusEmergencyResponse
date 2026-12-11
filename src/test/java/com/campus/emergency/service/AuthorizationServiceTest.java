
package com.campus.emergency.service;

import com.campus.emergency.dao.UserDAO;
import com.campus.emergency.model.User;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import com.campus.emergency.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
class AuthorizationServiceTest {

    private final AuthorizationService authorizationService =
            new AuthorizationService();

    private final UserDAO userDAO = new UserDAO();

    private User createTestUser(
            String username,
            String role,
            boolean active
    ) throws SQLException {

        User user = new User(
                0,
                username,
                "hashedPassword",
                role,
                active
        );

        assertTrue(userDAO.createUser(user));

        return userDAO.findByUsername(username);
    }
    private void updateUser(String username, String column, String value)
            throws SQLException {

        if (!column.equals("is_active") && !column.equals("role")) {
            throw new IllegalArgumentException("Invalid column.");
        }

        String sql = "UPDATE users SET " + column + " = ? WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, value);
            statement.setString(2, username);

            assertEquals(1, statement.executeUpdate());
        }
    }
    @Test
    void activeReporterCanAccessReporterOperations()
            throws SQLException {

        User reporter = createTestUser(
                "test_reporter_" + System.nanoTime(),
                "REPORTER",
                true
        );

        assertDoesNotThrow(() ->
                authorizationService.requireRole(
                        reporter, "REPORTER"));
    }

    @Test
    void activeResponderCanAccessResponderOperations()
            throws SQLException {

        User responder = createTestUser(
                "test_responder_" + System.nanoTime(),
                "RESPONDER",
                true
        );

        assertDoesNotThrow(() ->
                authorizationService.requireRole(
                        responder, "RESPONDER"));
    }

    @Test
    void wrongRoleIsRejected() throws SQLException {

        User reporter = createTestUser(
                "wrong_role_" + System.nanoTime(),
                "REPORTER",
                true
        );

        assertThrows(SecurityException.class, () ->
                authorizationService.requireRole(
                        reporter, "ADMIN"));
    }

    @Test
    void inactiveUserIsRejected() throws SQLException {

        User inactiveUser = createTestUser(
                "inactive_user_" + System.nanoTime(),
                "ADMIN",
                false
        );

        assertThrows(SecurityException.class, () ->
                authorizationService.requireRole(
                        inactiveUser, "ADMIN"));
    }

    @Test
    void nullUserIsRejected() {

        assertThrows(SecurityException.class, () ->
                authorizationService.requireRole(
                        null, "ADMIN"));
    }

    @Test
    void changedRoleCannotUseOldPermissions() throws SQLException {

        User responder = createTestUser(
                "changed_role_" + System.nanoTime(),
                "RESPONDER",
                true
        );

        updateUser(responder.getUsername(), "role", "REPORTER");

        assertThrows(SecurityException.class, () ->
                authorizationService.requireRole(responder, "RESPONDER"));
    }
    @Test
    void deactivatedAccountCannotUseExistingSession() throws SQLException {

        User responder = createTestUser(
                "deactivated_session_" + System.nanoTime(),
                "RESPONDER",
                true
        );

        updateUser(responder.getUsername(), "is_active", "0");

        assertThrows(SecurityException.class, () ->
                authorizationService.requireRole(responder, "RESPONDER"));
    }
}
