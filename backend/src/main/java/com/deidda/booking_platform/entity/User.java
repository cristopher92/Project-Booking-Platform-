package com.deidda.booking_platform.entity;

import com.deidda.booking_platform.enums.HostStatus;
import com.deidda.booking_platform.enums.UserStatus;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="app_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name="first_name", nullable = false, unique = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, unique = false, length = 100)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password", nullable = false, unique = false, length = 255)
    private String password;

    @Column(name = "phone", nullable = true, unique = false, length = 30)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "host_status", nullable = true, unique = false, length = 20)
    private HostStatus hostStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_status", nullable = false, unique = false, length = 20)
    private UserStatus userStatus = UserStatus.ACTIVE;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE)
    private List<UserRole> userRoles = new ArrayList<>();



    public User(String firstName, String lastName, String email, String password, String phone, HostStatus hostStatus) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.hostStatus = hostStatus;
    }

    public User() {}

    /** Updates the audit timestamp before the entity is persisted. */
    @PrePersist
    protected void onCreate() {
        updatedAt = OffsetDateTime.now();
    }

    /** Updates the audit timestamp before the entity is modified. */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    /** Returns the user identifier. */
    public Long getId() {
        return id;
    }

    /** Sets the user identifier. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Returns the user's first name. */
    public String getFirstName() {
        return firstName;
    }

    /** Sets the user's first name. */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /** Returns the user's last name. */
    public String getLastName() {
        return lastName;
    }

    /** Sets the user's last name. */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /** Returns the user's email address. */
    public String getEmail() {
        return email;
    }

    /** Sets the user's email address. */
    public void setEmail(String email) {
        this.email = email;
    }

    /** Returns the encoded password. */
    public String getPassword() {
        return password;
    }

    /** Sets the encoded password. */
    public void setPassword(String password) {
        this.password = password;
    }

    /** Returns the user's phone number. */
    public String getPhone() {
        return phone;
    }

    /** Sets the user's phone number. */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /** Returns the host status. */
    public HostStatus getHostStatus() {
        return hostStatus;
    }

    /** Sets the host status. */
    public void setHostStatus(HostStatus hostStatus) {
        this.hostStatus = hostStatus;
    }

    /** Returns the account status. */
    public UserStatus getUserStatus() {
        return userStatus;
    }

    /** Sets the account status. */
    public void setUserStatus(UserStatus userStatus) {
        this.userStatus = userStatus;
    }

    /** Returns the creation timestamp. */
    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    /** Sets the creation timestamp. */
    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** Returns the last-update timestamp. */
    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    /** Sets the last-update timestamp. */
    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /** Returns the user's role assignments. */
    public List<UserRole> getUserRoles() {
        return userRoles;
    }


    /** Adds a role assignment and associates it with this user. */
    public void addUserRole(UserRole userRole) {
        userRoles.add(userRole);
        userRole.setUser(this);
    }

    /** Returns a string representation of the user without exposing the password. */
    @Override
    public String toString() {
        return "User{" + "userStatus=" + userStatus + ", hostStatus=" + hostStatus + ", phone='" + phone + '\'' + ", email='" + email + '\'' + ", lastName='" + lastName + '\'' + ", firstName='" + firstName + '\'' + '}';
    }
}
