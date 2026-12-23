package com.deidda.booking_platform.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "user_role")
public class UserRole {

    @EmbeddedId
    private UserRoleId id = new UserRoleId();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("roleId")
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(name = "assigned_at", insertable = false, updatable = false)
    private OffsetDateTime assignedAt;

    public UserRole(Role role) {
        this.role = role;
    }

    protected UserRole() {}

    /** Returns the composite identifier. */
    public UserRoleId getId() {
        return id;
    }

    /** Sets the composite identifier. */
    public void setId(UserRoleId id) {
        this.id = id;
    }

    /** Returns the associated user. */
    public User getUser() {
        return user;
    }

    /** Sets the associated user. */
    public void setUser(User user) {
        this.user = user;
    }

    /** Returns the associated role. */
    public Role getRole() {
        return role;
    }

    /** Sets the associated role. */
    public void setRole(Role role) {
        this.role = role;
    }

    /** Returns the assignment timestamp. */
    public OffsetDateTime getAssignedAt() {
        return assignedAt;
    }

    /** Returns a string representation of the role assignment. */
    @Override
    public String toString() {
        return "UserRole{" +
                "id=" + id +
                ", assignedAt=" + assignedAt +
                '}';
    }
}
