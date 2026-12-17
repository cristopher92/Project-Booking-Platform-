package com.deidda.booking_platform.service.user;

import com.deidda.booking_platform.dto.user.request.UserRegistrationRequest;
import com.deidda.booking_platform.dto.user.response.UserResponse;
import com.deidda.booking_platform.entity.Role;
import com.deidda.booking_platform.entity.User;
import com.deidda.booking_platform.entity.UserRole;
import com.deidda.booking_platform.entity.UserRoleId;
import com.deidda.booking_platform.enums.HostStatus;
import com.deidda.booking_platform.enums.RoleName;
import com.deidda.booking_platform.enums.UserStatus;
import com.deidda.booking_platform.exception.user.*;
import com.deidda.booking_platform.repository.RoleRepository;
import com.deidda.booking_platform.repository.UserRepository;
import com.deidda.booking_platform.repository.UserRoleRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;



@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;



    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, RoleRepository roleRepository, UserRoleRepository userRoleRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
    }


    /*************************
     *      Find Users        *
     *************************/

    /**
     * Restituisce una pagina di tutti gli utenti.
     * @param pageable impostazioni di paginazione e ordinamento
     * @return pagina degli utenti convertiti in risposte
     * @throws IllegalArgumentException se {@code pageable} è {@code null}
     */
    public Page<UserResponse> findAll(Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return userRepository.findAll(pageable)
                .map(this::mapUserToUserResponse);
    }

    /**
     * Restituisce una pagina degli utenti associati al ruolo indicato.
     * @param role ruolo da usare come filtro
     * @param pageable impostazioni di paginazione e ordinamento
     * @return pagina degli utenti con il ruolo indicato
     * @throws IllegalArgumentException se {@code role} o {@code pageable} è {@code null}
     */
    public Page<UserResponse> findAllByRole(Role role, Pageable pageable) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return userRoleRepository.findAllByRole(role, pageable).map(this::mapUserToUserResponse);
    }


    /**
     * Restituisce una pagina degli utenti con lo stato host indicato.
     * @param hostStatus stato host da usare come filtro
     * @param pageable impostazioni di paginazione e ordinamento
     * @return pagina degli utenti con lo stato host indicato
     * @throws IllegalArgumentException se {@code hostStatus} o {@code pageable} è {@code null}
     */
    public Page<UserResponse> findAllByHostStatus(HostStatus hostStatus, Pageable pageable) {
        if (hostStatus == null) {
            throw new IllegalArgumentException("Host status cannot be null");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return userRepository.findByHostStatus(hostStatus, pageable)
                .map(this::mapUserToUserResponse);
    }

    /**
     * Restituisce una pagina degli utenti con lo stato account indicato.
     * @param userStatus stato account da usare come filtro
     * @param pageable impostazioni di paginazione e ordinamento
     * @return pagina degli utenti con lo stato account indicato
     * @throws IllegalArgumentException se {@code userStatus} o {@code pageable} è {@code null}
     */
    public Page<UserResponse> findAllByUserStatus(UserStatus userStatus, Pageable pageable) {
        if (userStatus == null) {
            throw new IllegalArgumentException("User status cannot be null");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return userRepository.findByUserStatus(userStatus, pageable)
                .map(this::mapUserToUserResponse);
    }

    /**
     * Aggiorna lo stato host dell'utente identificato.
     * @param id identificativo positivo dell'utente
     * @param hostStatus nuovo stato host
     * @throws IllegalArgumentException se l'ID non è positivo o lo stato è {@code null}
     * @throws UserNotFoundException se l'utente non esiste
     */
    @Transactional
    public void updateHostStatus(Long id, HostStatus hostStatus) {
        validateUserId(id);
        if (hostStatus == null) {
            throw new IllegalArgumentException("Host status cannot be null");
        }
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );
        user.setHostStatus(hostStatus);
        userRepository.save(user);
    }



    /**
     * Aggiorna lo stato dell'account dell'utente identificato.
     * @param id identificativo positivo dell'utente
     * @param userStatus nuovo stato dell'account
     * @throws IllegalArgumentException se l'ID non è positivo o lo stato è {@code null}
     * @throws UserNotFoundException se l'utente non esiste
     */
    @Transactional
    public void updateUserStatus(Long id, UserStatus userStatus) {
        validateUserId(id);
        if (userStatus == null) {
            throw new IllegalArgumentException("User status cannot be null");
        }
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );
        user.setUserStatus(userStatus);
        userRepository.save(user);
    }


    /**
     * Finds a user by ID and maps the user to a response.
     *
     * @param id ID of the user to find; must be positive
     * @return the response containing the user's details
     * @throws IllegalArgumentException if {@code id} is {@code null} or not positive
     * @throws UserNotFoundException if no user with the given ID exists
     */
    public UserResponse findById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid id");
        }
        User user =  userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id));
        return mapUserToUserResponse(user);
    }

    /**
     * Cerca un utente tramite indirizzo email.
     * @param email indirizzo email da cercare
     * @return dati dell'utente trovato
     * @throws IllegalArgumentException se l'email è {@code null} o vuota
     * @throws UserNotFoundException se non esiste un utente con quell'email
     */
    public UserResponse findByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email");
        }
        User user = userRepository.findByEmail(email).orElseThrow(
                () -> new UserNotFoundException("User not found with email: " + email)
        );

        return mapUserToUserResponse(user);

    }


    /**
     * Cerca un utente tramite numero di telefono.
     * @param phone numero di telefono da cercare
     * @return dati dell'utente trovato
     * @throws IllegalArgumentException se il numero è {@code null} o vuoto
     * @throws UserNotFoundException se non esiste un utente con quel numero
     */
    public UserResponse findByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Invalid phone number");
        }
        User user = userRepository.findByPhone(phone).orElseThrow(
                () -> new UserNotFoundException("User not found with phone: " + phone)
        );
        return mapUserToUserResponse(user);
    }






    /*************************
     *      User Creation    *
     *************************/

    /**
     * Crea un account, codifica la password e assegna il ruolo base.
     * @param userRequest dati di registrazione
     * @return dati dell'utente creato
     * @throws IllegalArgumentException se la richiesta o un campo obbligatorio non è valido
     * @throws EmailAlreadyExistEsception se l'email è già utilizzata
     * @throws PhoneAlreadyExistEsception se il telefono è già utilizzato
     * @throws RoleNotFoundException se il ruolo base non è configurato
     */
    @Transactional
    public UserResponse createUser(UserRegistrationRequest userRequest) {
        if (userRequest == null) {
            throw new IllegalArgumentException("UserRegistrationRequest cannot be null");
        }
        String firstName = userRequest.firstName();
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("Invalid first name");
        }
        String lastName = userRequest.lastName();
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Invalid last name");
        }
        String email = userRequest.email();
        if ( email== null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email");
        }
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistEsception(email);
        }
        String phone = userRequest.phone();
        if ( phone == null || phone.isBlank()) {
            phone = null;
        } else if ( userRepository.existsByPhone(phone)) {
            throw new PhoneAlreadyExistEsception(phone);
        }
        String password = userRequest.password();
        if ( password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid password");
        }

        String encryptPassword = passwordEncoder.encode(password);
        User user = new User(
                firstName,
                lastName,
                email,
                encryptPassword,
                phone,
                null
        );

        User savedUser =  userRepository.save(user);

        addRoleToUser(savedUser.getId(), RoleName.USER);

        return mapUserToUserResponse(savedUser);
    }


    /**
     * Registra una richiesta di abilitazione host e assegna il relativo ruolo.
     * @param userId identificativo positivo dell'utente
     * @return dati aggiornati dell'utente
     * @throws IllegalArgumentException se l'identificativo non è positivo
     * @throws UserNotFoundException se l'utente non esiste
     * @throws IllegalStateException se esiste già una richiesta o uno stato host
     * @throws RoleNotFoundException se il ruolo host non è configurato
     */
    @Transactional
    public UserResponse requestHostUpgrade(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user id");
        }

        User user = userRepository.findById(userId).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + userId)
        );

        if (user.getHostStatus() != null) {
            throw new IllegalStateException("Host request already exists for user: " + userId);
        }

        user.setHostStatus(HostStatus.PENDING);
        userRepository.save(user);
        addRoleToUser(userId, RoleName.HOST);

        return mapUserToUserResponse(user);
    }

    /**
     * Elimina l'utente identificato.
     * @param id identificativo positivo dell'utente
     * @throws IllegalArgumentException se l'identificativo non è positivo
     * @throws UserNotFoundException se l'utente non esiste
     */
    @Transactional
    public void deleteUserByID(Long id) {
        validateUserId(id);
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }





    /*************************
     *      Update field     *
     *************************/



    /**
     * Aggiorna il nome dell'utente.
     * @param id identificativo positivo dell'utente
     * @param name nuovo nome, non nullo né vuoto
     * @throws IllegalArgumentException se l'ID o il nome non è valido
     * @throws UserNotFoundException se l'utente non esiste
     */
    public void updateFirstName(Long id, String name){
        validateUserId(id);
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid first name");
        }
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );
        user.setFirstName(name);
        userRepository.save(user);
    }

    /**
     * Aggiorna il cognome dell'utente.
     * @param id identificativo positivo dell'utente
     * @param name nuovo cognome, non nullo né vuoto
     * @throws IllegalArgumentException se l'ID o il cognome non è valido
     * @throws UserNotFoundException se l'utente non esiste
     */
    public void updateLastName(Long id, String name){
        validateUserId(id);
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid last name");
        }
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );
        user.setLastName(name);
        userRepository.save(user);
    }

    /**
     * Aggiorna l'indirizzo email dell'utente.
     * @param id identificativo positivo dell'utente
     * @param email nuovo indirizzo email, non nullo né vuoto
     * @throws IllegalArgumentException se l'ID o l'email non è valido
     * @throws UserNotFoundException se l'utente non esiste
     */
    public void updateEmail(Long id, String email){
        validateUserId(id);
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email");
        }
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );
        user.setEmail(email);
        userRepository.save(user);
    }

    /**
     * Aggiorna il numero di telefono dell'utente; {@code null} rimuove il numero.
     * @param id identificativo positivo dell'utente
     * @param phone nuovo numero, oppure {@code null}
     * @throws IllegalArgumentException se l'identificativo non è positivo
     * @throws UserNotFoundException se l'utente non esiste
     */
    public void updatePhone(Long id, String phone){
        validateUserId(id);
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );
        user.setPhone(phone);
        userRepository.save(user);
    }



    /*************************
     *      Service Methods     *
     *************************/

    /**
     * Converte un'entità utente nel DTO restituito dal service.
     * @param user entità da convertire
     * @return rappresentazione DTO dell'utente
     */
    private UserResponse mapUserToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getUserStatus(),
                user.getHostStatus(),
                user.getCreatedAt()
        );
    }

    /**
     * Verifica che l'identificativo utente sia presente e positivo.
     * @param id identificativo da verificare
     * @throws IllegalArgumentException se l'ID è {@code null} o non positivo
     */
    private void validateUserId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid user id");
        }
    }


    /**
     * Associa un ruolo all'utente.
     * @param userId identificativo dell'utente
     * @param roleName nome del ruolo da assegnare
     * @return {@code true} se l'associazione è stata salvata
     * @throws RoleNotFoundException se il ruolo non esiste
     * @throws UserNotFoundException se l'utente non esiste
     * @throws UserRoleAlreadyExistException se l'utente possiede già il ruolo
     */
    @Transactional
    public boolean addRoleToUser(Long userId, RoleName roleName) {
        Role role  = roleRepository.findByName(roleName).orElseThrow(
                () -> new RoleNotFoundException("Role not found: " + roleName )
        );

        User user = userRepository.findById(userId).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + userId)
        );
        UserRoleId userRoleId = new UserRoleId(user.getId(), role.getId());
        if (userRoleRepository.existsById(userRoleId)) {
            throw new UserRoleAlreadyExistException("User already has this role");
        }
        UserRole userRole = new UserRole(role);
        user.addUserRole(userRole);
        userRoleRepository.save(userRole);
        return true;

    }



}
