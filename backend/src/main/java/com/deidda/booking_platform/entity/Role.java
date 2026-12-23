package com.deidda.booking_platform.entity;

import com.deidda.booking_platform.enums.RoleName;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "app_role")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "name", nullable = false, unique = true)
    private RoleName name;

    @OneToMany(mappedBy = "role")
    private List<UserRole> userRoles = new ArrayList<>();


    public Role(RoleName name) {
        this.name = name;
    }
    public Role() {}

    /** Returns the role identifier. */
    public Long getId() {
        return id;
    }

    /** Sets the role identifier. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Returns the role name. */
    public RoleName getName() {
        return name;
    }

    /** Sets the role name. */
    public void setName(RoleName name) {
        this.name = name;
    }

    /** Returns the users associated with this role. */
    public List<UserRole> getUserRoles() {
        return userRoles;
    }

    /** Sets the users associated with this role. */
    public void setUserRoles(List<UserRole> userRoles) {
        this.userRoles = userRoles;
    }

    /** Returns a string representation of the role. */
    @Override
    public String toString() {
        return "Role{" + "id=" + id + ", name='" + name + '\'' + '}';
    }

}
