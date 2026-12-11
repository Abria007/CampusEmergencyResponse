
package com.campus.emergency.service;

import com.campus.emergency.model.User;
import java.time.Instant;

public final class AuthenticatedSession {

    private final User user;
    private volatile boolean active = true;
    private final Instant createdAt;
    private static final long SESSION_TIMEOUT_MINUTES = 30;

    // Only classes in this package can create sessions directly.
    AuthenticatedSession(User user) {
        this(user, Instant.now());
    }

    AuthenticatedSession(User user, Instant createdAt) {
        if (user == null || !user.isActive() || createdAt == null) {
            throw new SecurityException(
                    "An active authenticated user is required."
            );
        }

        this.user = user;
        this.createdAt = createdAt;
    }

    public int getUserId() {
        return user.getId();
    }

    public String getUsername() {
        return user.getUsername();
    }

    public String getRole() {
        return user.getRole();
    }

    public boolean isActive() {
        if (!active) {
            return false;
        }

        Instant expiryTime = createdAt.plusSeconds(
                SESSION_TIMEOUT_MINUTES * 60
        );

        if (Instant.now().isAfter(expiryTime)) {
            active = false;
            return false;
        }

        return true;
    }

    // Invalidates this particular session.
    void invalidate() {
        active = false;
    }

    User getUser() {
        return user;
    }
}
