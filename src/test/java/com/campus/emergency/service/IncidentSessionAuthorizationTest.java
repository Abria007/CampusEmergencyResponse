
package com.campus.emergency.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.campus.emergency.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeAll;
import com.campus.emergency.database.DatabaseInitializer;
class IncidentSessionAuthorizationTest {

    private AuthService authService;
    private IncidentService incidentService;

    @BeforeAll
    static void initializeDatabase() throws Exception {
        DatabaseInitializer.createTables();
    }
    @BeforeEach
    void setUp() {
        authService = new AuthService();
        incidentService = new IncidentService();

    }

    @Test
    void reportingWithoutSessionIsRejected() {
        assertThrows(SecurityException.class, () ->
                incidentService.reportIncident(
                        null, "FIRE", "Fire in laboratory", 1));
    }

    @Test
    void assigningWithoutSessionIsRejected() {
        assertThrows(SecurityException.class, () ->
                incidentService.assignResponder(null, 1, 1));
    }

    @Test
    void startingIncidentWithoutSessionIsRejected() {
        assertThrows(SecurityException.class, () ->
                incidentService.startIncident(null, 1));
    }

    @Test
    void resolvingIncidentWithoutSessionIsRejected() {
        assertThrows(SecurityException.class, () ->
                incidentService.resolveIncident(
                        null, 1, "Issue resolved"));
    }

    @Test
    void reporterCannotAssignIncident() throws SQLException {
        String username = "reporter_" + System.nanoTime();
        String password = "TestPass123";

        assertNotNull(authService.register(username, password));

        AuthenticatedSession session =
                authService.loginSession(username, password);

        assertNotNull(session);

        assertThrows(SecurityException.class, () ->
                incidentService.assignResponder(session, 1, 1));
    }

    @Test
    void reporterCannotStartIncident() throws SQLException {
        String username = "reporter_" + System.nanoTime();
        String password = "TestPass123";

        assertNotNull(authService.register(username, password));

        AuthenticatedSession session =
                authService.loginSession(username, password);

        assertNotNull(session);

        assertThrows(SecurityException.class, () ->
                incidentService.startIncident(session, 1));
    }

    @Test
    void reporterCannotResolveIncident() throws SQLException {
        String username = "reporter_" + System.nanoTime();
        String password = "TestPass123";

        assertNotNull(authService.register(username, password));

        AuthenticatedSession session =
                authService.loginSession(username, password);

        assertNotNull(session);

        assertThrows(SecurityException.class, () ->
                incidentService.resolveIncident(
                        session, 1, "Issue resolved"));
    }
    @Test
    void loggedOutSessionCannotReportIncident() throws SQLException {
        String username = "logout_reporter_" + System.nanoTime();
        String password = "TestPass123";

        assertTrue(authService.register(username, password));

        AuthenticatedSession session =
                authService.loginSession(username, password);

        assertNotNull(session);
        assertTrue(session.isActive());

        authService.logout(session);

        assertFalse(session.isActive());

        assertThrows(SecurityException.class, () ->
                incidentService.reportIncident(
                        session, "FIRE", "Fire in laboratory", 1));
    }
    @Test
    void loggedOutSessionCannotAssignIncident() throws SQLException {
        String username = "logout_assign_" + System.nanoTime();
        String password = "TestPass123";

        assertTrue(authService.register(username, password));

        AuthenticatedSession session =
                authService.loginSession(username, password);

        assertNotNull(session);

        authService.logout(session);

        assertThrows(SecurityException.class, () ->
                incidentService.assignResponder(session, 1, 1));
    }
    @Test
    void loggedOutSessionCannotStartIncident() throws SQLException {
        String username = "logout_start_" + System.nanoTime();
        String password = "TestPass123";

        assertTrue(authService.register(username, password));

        AuthenticatedSession session =
                authService.loginSession(username, password);

        assertNotNull(session);

        authService.logout(session);

        assertThrows(SecurityException.class, () ->
                incidentService.startIncident(session, 1));
    }
    @Test
    void loggedOutSessionCannotResolveIncident() throws SQLException {
        String username = "logout_resolve_" + System.nanoTime();
        String password = "TestPass123";

        assertTrue(authService.register(username, password));

        AuthenticatedSession session =
                authService.loginSession(username, password);

        assertNotNull(session);

        authService.logout(session);

        assertThrows(SecurityException.class, () ->
                incidentService.resolveIncident(
                        session, 1, "Issue resolved"));
    }
    @Test
    void deactivatedAccountCannotReportIncident() throws SQLException {
        String username = "inactive_reporter_" + System.nanoTime();
        String password = "TestPass123";

        assertTrue(authService.register(username, password));

        AuthenticatedSession session =
                authService.loginSession(username, password);

        assertNotNull(session);

        String sql = "UPDATE users SET is_active = 0 WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            assertEquals(1, statement.executeUpdate());
        }

        assertThrows(SecurityException.class, () ->
                incidentService.reportIncident(
                        session, "FIRE", "Fire in laboratory", 1));
    }
    @Test
    void deactivatedAdminCannotAssignIncident() throws SQLException {
        String username = "inactive_admin_" + System.nanoTime();
        String password = "TestPass123";

        assertTrue(authService.register(username, password));

        String sql = "UPDATE users SET role = 'ADMIN' WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            assertEquals(1, statement.executeUpdate());
        }

        AuthenticatedSession session =
                authService.loginSession(username, password);

        assertNotNull(session);
        assertEquals("ADMIN", session.getRole());

        sql = "UPDATE users SET is_active = 0 WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            assertEquals(1, statement.executeUpdate());
        }

        assertThrows(SecurityException.class, () ->
                incidentService.assignResponder(session, 1, 1));
    }
}
