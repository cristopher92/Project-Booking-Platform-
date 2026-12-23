package com.deidda.booking_platform.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class UserRoleId implements Serializable {

    @Column(name="user_id")
    private Long userId;
    @Column(name="role_id")
    private Long roleId;

    public UserRoleId() {}
    public UserRoleId(Long userId, Long roleId) {
        this.userId = userId;
        this.roleId = roleId;
    }

    /** Returns the user identifier in the composite key. */
    public Long getUserId() {
        return userId;
    }

    /** Sets the user identifier in the composite key. */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /** Returns the role identifier in the composite key. */
    public Long getRoleId() {
        return roleId;
    }

    /** Sets the role identifier in the composite key. */
    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    /** Compares composite keys by user and role identifiers. */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserRoleId that = (UserRoleId) o;
        return Objects.equals(userId, that.userId) && Objects.equals(roleId, that.roleId);
    }

    /** Returns the hash code of the composite key. */
    @Override
    public int hashCode() {
        return Objects.hash(userId, roleId);
    }
}
