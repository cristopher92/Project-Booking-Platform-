package com.deidda.booking_platform.controller.user;

import com.deidda.booking_platform.dto.user.request.ChangePasswordRequest;
import com.deidda.booking_platform.dto.user.request.UserRegistrationRequest;
import com.deidda.booking_platform.dto.user.response.UserResponse;
import com.deidda.booking_platform.enums.HostStatus;
import com.deidda.booking_platform.enums.RoleName;
import com.deidda.booking_platform.enums.UserStatus;
import com.deidda.booking_platform.repository.UserRepository;
import com.deidda.booking_platform.service.user.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api")
@Tag(name = "Users", description = "User account management endpoints")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;


    public UserController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }


    /****************
     *     GET      *
     ***************/

    /**
     * Returns a paginated list of all users.
     *
     * @param pageable pagination and sorting parameters
     * @return a page of users
     */
    @Operation(summary = "Get all users")
    @ApiResponse(responseCode = "200", description = "Users retrieved successfully")
    @GetMapping("/users")
    public Page<UserResponse> getUsers(Pageable pageable) {
        return userService.findAll(pageable);
    }

    /**
     * Returns users assigned to the specified role.
     *
     * @param roleName role used to filter users
     * @param pageable pagination and sorting parameters
     * @return a page of users assigned to the role
     */
    @Operation(summary = "Get users by role")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid role name")
    })
    @GetMapping("/users/by-role/{roleName}")
    public Page<UserResponse> getUsersByRole(
            @PathVariable("roleName") RoleName roleName,
            Pageable pageable) {
        return userService.findAllByRole(roleName, pageable);
    }

    /**
     * Returns users with the specified host status.
     *
     * @param hostStatus host status used to filter users
     * @param pageable pagination and sorting parameters
     * @return a page of users with the specified host status
     */
    @Operation(summary = "Get users by host status")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid host status")
    })
    @GetMapping("/users/by-host-status/{hostStatus}")
    public Page<UserResponse> getUsersByHostStatus(
            @PathVariable("hostStatus") HostStatus hostStatus,
            Pageable pageable) {
        return userService.findAllByHostStatus(hostStatus, pageable);
    }

    /**
     * Returns users with the specified account status.
     *
     * @param userStatus account status used to filter users
     * @param pageable pagination and sorting parameters
     * @return a page of users with the specified account status
     */
    @Operation(summary = "Get users by account status")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid user status")
    })
    @GetMapping("/users/by-user-status/{userStatus}")
    public Page<UserResponse> getUsersByUserStatus(
            @PathVariable("userStatus") UserStatus userStatus,
            Pageable pageable) {
        return userService.findAllByUserStatus(userStatus, pageable);
    }

    /**
     * Returns a user by identifier.
     *
     * @param id user identifier
     * @return the requested user
     */
    @Operation(summary = "Get a user by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "400", description = "Invalid user ID")
    })
    @GetMapping("/users/{id}")
    public UserResponse getUserById(@PathVariable("id") Long id) {
        return userService.findById(id);
    }

    /**
     * Returns a user by email address.
     *
     * @param email email address used to search the user
     * @return the requested user
     */
    @Operation(summary = "Get a user by email")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/users/by-email")
    public UserResponse getUserByEmail(
            @RequestParam("email") String email) {
        return userService.findByEmail(email);
    }

    /**
     * Returns a user by phone number.
     *
     * @param phone phone number used to search the user
     * @return the requested user
     */
    @Operation(summary = "Get a user by phone number")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/users/by-phone")
    public UserResponse getUserByPhone(
            @RequestParam("phone") String phone) {
        return userService.findByPhone(phone);
    }



    /*****************
     *     POST      *
     ****************/



    /**
     * Creates a new user account.
     *
     * @param userRequest user registration data
     * @return the created user
     */
    @Operation(summary = "Create a user account")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid registration data"),
            @ApiResponse(responseCode = "409", description = "Email or phone already exists")
    })
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/users")
    public UserResponse createUser(@Valid @RequestBody UserRegistrationRequest userRequest) {
        return userService.createUser(userRequest);
    }

    /**
     * Submits a host upgrade request for a user.
     *
     * @param id user identifier
     * @return the updated user
     */
    @Operation(summary = "Request host upgrade")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Host upgrade requested successfully"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "Host request already exists")
    })
    @PostMapping("/users/{id}/host-request")
    public UserResponse requestHostUpgrade(@PathVariable("id") Long id) {
        return userService.requestHostUpgrade(id);
    }

    /** Changes the password of the authenticated user. */
    @Operation(summary = "Change current user password")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Password changed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid password or current password"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/users/me/password")
    public void changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changeCurrentUserPassword(request.currentPassword(), request.newPassword());
    }

    /**
     * Assigns a role to a user.
     *
     * @param id user identifier
     * @param roleName role to assign
     */
    @Operation(summary = "Assign a role to a user")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Role assigned successfully"),
            @ApiResponse(responseCode = "404", description = "User or role not found"),
            @ApiResponse(responseCode = "409", description = "User already has this role")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping("/users/{id}/roles/{roleName}")
    public void addRoleToUser(
            @PathVariable("id") Long id,
            @PathVariable("roleName") RoleName roleName) {
        userService.addRoleToUser(id, roleName);
    }


    /****************
     *    PATCH     *
     ***************/

    /**
     * Updates the host status of a user.
     *
     * @param id user identifier
     * @param hostStatus new host status
     */
    @Operation(summary = "Update user host status")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Host status updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "400", description = "Invalid host status")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/users/{id}/host-status")
    public void updateHostStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") HostStatus hostStatus) {
        userService.updateHostStatus(id, hostStatus);
    }

    /**
     * Updates the account status of a user.
     *
     * @param id user identifier
     * @param userStatus new account status
     */
    @Operation(summary = "Update user account status")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Account status updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "400", description = "Invalid user status")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/users/{id}/user-status")
    public void updateUserStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") UserStatus userStatus) {
        userService.updateUserStatus(id, userStatus);
    }

    /**
     * Updates the first name of a user.
     *
     * @param id user identifier
     * @param name new first name
     */
    @Operation(summary = "Update user first name")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "First name updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "400", description = "Invalid first name")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/users/{id}/first-name")
    public void updateFirstName(
            @PathVariable("id") Long id,
            @RequestParam("name") String name) {
        userService.updateFirstName(id, name);
    }

    /**
     * Updates the last name of a user.
     *
     * @param id user identifier
     * @param name new last name
     */
    @Operation(summary = "Update user last name")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Last name updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "400", description = "Invalid last name")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/users/{id}/last-name")
    public void updateLastName(
            @PathVariable("id") Long id,
            @RequestParam("name") String name) {
        userService.updateLastName(id, name);
    }

    /**
     * Updates the email address of a user.
     *
     * @param id user identifier
     * @param email new email address
     */
    @Operation(summary = "Update user email")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Email updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "Email already exists"),
            @ApiResponse(responseCode = "400", description = "Invalid email")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/users/{id}/email")
    public void updateEmail(
            @PathVariable("id") Long id,
            @RequestParam("email") String email) {
        userService.updateEmail(id, email);
    }

    /**
     * Updates or removes the phone number of a user.
     *
     * @param id user identifier
     * @param phone new phone number, or null to remove it
     */
    @Operation(summary = "Update or remove user phone number")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Phone updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "Phone already exists")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PatchMapping("/users/{id}/phone")
    public void updatePhone(
            @PathVariable("id") Long id,
            @RequestParam(value = "phone", required = false) String phone) {
        userService.updatePhone(id, phone);
    }


    /*****************
     *    DELETE     *
     ****************/

    /**
     * Deletes a user account.
     *
     * @param id user identifier
     */
    @Operation(summary = "Delete a user account")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable("id") Long id) {
        userService.deleteUserByID(id);
    }



}
