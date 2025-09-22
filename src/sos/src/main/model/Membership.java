package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Membership implements Serializable {
    private static final long serialVersionUID = 2314168382971831767L; // for serialization compatibility
    private final String username;
    private boolean joined;
    private final LocalDateTime invitedAt;
    private LocalDateTime joinedAt;

    public Membership(String username) {
        this.username = username;
        this.invitedAt = LocalDateTime.now();
        this.joined = false;
        this.joinedAt = null;
    }

    public String getUsername() {
        return username;
    }

    public boolean hasJoined() {
        return joined;
    }

    public void setJoined() {
        this.joined = true;
        this.joinedAt = LocalDateTime.now();
    }

    public LocalDateTime getInvitedAt() {
        return invitedAt;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    @Override
    public String toString() {
        return username + (joined ? " (joined)" : " (invited)");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Membership)) return false;
        Membership that = (Membership) o;
        return username.equals(that.username);
    }

    @Override
    public int hashCode() {
        return username.hashCode();
    }
}