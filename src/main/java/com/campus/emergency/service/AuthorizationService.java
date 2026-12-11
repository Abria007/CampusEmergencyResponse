
package com.campus.emergency.service;

import com.campus.emergency.dao.UserDAO;
import com.campus.emergency.model.User;

import java.sql.SQLException;
import java.util.Arrays;

public class AuthorizationService {

    private final UserDAO userDAO;

    public AuthorizationService() {
        this.userDAO = new UserDAO();
    }

    public void requireActiveUser(User user) throws SQLException {

        if (user == null) {
            throw new SecurityException(
                    "Authentication is required."
            );
        }

        User currentUser = userDAO.findById(user.getId());

        if (currentUser == null || !currentUser.isActive()) {
            throw new SecurityException(
                    "This account is inactive or no longer exists."
            );
        }
    }

    public void requireRole(User user, String... allowedRoles)
            throws SQLException {

        if (user == null) {
            throw new SecurityException(
                    "Authentication is required."
            );
        }

        User currentUser = userDAO.findById(user.getId());

        if (currentUser == null || !currentUser.isActive()) {
            throw new SecurityException(
                    "This account is inactive or no longer exists."
            );
        }

        String currentRole = currentUser.getRole();

        if (currentRole == null ||
                Arrays.stream(allowedRoles)
                        .noneMatch(role ->
                                role != null &&
                                        role.equalsIgnoreCase(currentRole))) {

            throw new SecurityException(
                    "You do not have permission to perform this operation."
            );
        }
    }
}
