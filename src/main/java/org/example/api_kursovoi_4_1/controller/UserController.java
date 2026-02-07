package org.example.api_kursovoi_4_1.controller;

import org.example.api_kursovoi_4_1.dto.UserDTO;
import org.example.api_kursovoi_4_1.entity.LogAuth;
import org.example.api_kursovoi_4_1.entity.Role;
import org.example.api_kursovoi_4_1.entity.User;
import org.example.api_kursovoi_4_1.repository.LogAuthRepository;
import org.example.api_kursovoi_4_1.repository.RoleRepository;
import org.example.api_kursovoi_4_1.repository.UserRepository;
import org.example.api_kursovoi_4_1.service.PasswordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordService passwordService;
    private final LogAuthRepository logAuthRepository;  // Для логирования

    @Autowired
    public UserController(UserRepository userRepository, RoleRepository roleRepository,
                          PasswordService passwordService, LogAuthRepository logAuthRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordService = passwordService;
        this.logAuthRepository = logAuthRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(@RequestBody Map<String, String> request) {
        try {
            String login = request.get("login");
            String password = request.get("password");
            if (login == null || password == null) {
                throw new RuntimeException("Login and password are required");
            }

            // Проверяем уникальность login
            if (userRepository.findByLogin(login).isPresent()) {
                throw new RuntimeException("Login already exists: " + login);
            }

            // Находим роль user (id=1)
            Role role = roleRepository.findById(1)
                    .orElseThrow(() -> new RuntimeException("Default user role not found"));

            User user = new User();
            user.setLogin(login);
            user.setPasswordHash(passwordService.hashPassword(password));
            user.setRole(role);
            user.setIsActive(true);
            User savedUser = userRepository.save(user);

            Map<String, Object> response = new HashMap<>();
            response.put("status", 200);
            response.put("userId", savedUser.getId());
            response.put("message", "User registered successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", 400);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginUser(@RequestBody Map<String, String> request) {
        String ipAddress = request.get("ipAddress") != null ? request.get("ipAddress") : "unknown";
        LogAuth logEntry = createLogEntry(null, ipAddress, false);

        try {
            String login = request.get("login");
            String password = request.get("password");
            if (login == null || password == null) {
                throw new RuntimeException("Login and password are required");
            }

            Optional<User> optionalUser = userRepository.findByLogin(login);
            if (optionalUser.isEmpty()) {
                throw new RuntimeException("Invalid login or password");
            }

            User user = optionalUser.get();

            if (!passwordService.matches(password, user.getPasswordHash())) {
                throw new RuntimeException("Invalid login or password");
            }

            // Успешный логин
            user.setLastLogin(OffsetDateTime.now());
            userRepository.save(user);

            // Обновляем лог: success=true, user
            logEntry.setUser(user);
            logEntry.setSuccess(true);
            logAuthRepository.save(logEntry);

            Map<String, Object> response = new HashMap<>();
            response.put("status", 200);
            response.put("userId", user.getId());
            response.put("message", "Login successful");
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            // Неудачный логин: сохраняем как есть (success=false, user=null)
            logAuthRepository.save(logEntry);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", 401);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(401).body(errorResponse);
        }
    }

    // Метод для создания LogAuth (IP опционален через параметр)
    private LogAuth createLogEntry(User user, String ipAddress, boolean success) {
        LogAuth log = new LogAuth();
        log.setUser(user);  // null для failure
        log.setTimeAuth(OffsetDateTime.now());
        log.setIpAddress(ipAddress);
        log.setSuccess(success);
        return log;
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addUser(@RequestBody UserDTO dto) {
        try {
            User user = new User();
            user.setLogin(dto.getLogin());
            user.setPasswordHash(dto.getPasswordHash());
            Role role = roleRepository.findById(dto.getRoleId())
                    .orElseThrow(() -> new RuntimeException("Role not found"));
            user.setRole(role);
            user.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
            user.setName(dto.getName());
            user.setSecondName(dto.getSecondName());
            user.setPatronymicName(dto.getPatronymicName());
            user.setLastLogin(dto.getLastLogin());
            User savedUser = userRepository.save(user);

            Map<String, Object> response = new HashMap<>();
            response.put("status", 200);
            response.put("user", savedUser);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", 400);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping
    public ResponseEntity<Iterable<User>> getUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return ResponseEntity.ok(user);
    }

    @GetMapping("/list")
    public ResponseEntity<List<UserDTO>> getUsersList() {
        List<UserDTO> userDTOs = userRepository.findAll().stream()
                .map(user -> {
                    UserDTO dto = new UserDTO();
                    dto.setId(user.getId());
                    dto.setLogin(user.getLogin());
                    dto.setPasswordHash(user.getPasswordHash());
                    dto.setRoleId(user.getRole().getId());
                    dto.setIsActive(user.getIsActive());
                    dto.setName(user.getName());
                    dto.setSecondName(user.getSecondName());
                    dto.setPatronymicName(user.getPatronymicName());
                    dto.setCreatedAt(user.getCreatedAt());
                    dto.setUpdatedAt(user.getUpdatedAt());
                    dto.setLastLogin(user.getLastLogin());
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(userDTOs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Integer id, @RequestBody UserDTO dto) {
        User updateUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        if (dto.getLogin() != null) updateUser.setLogin(dto.getLogin());
        if (dto.getPasswordHash() != null) updateUser.setPasswordHash(dto.getPasswordHash());
        if (dto.getRoleId() != null) {
            Role role = roleRepository.findById(dto.getRoleId())
                    .orElseThrow(() -> new RuntimeException("Role not found"));
            updateUser.setRole(role);
        }
        if (dto.getIsActive() != null) updateUser.setIsActive(dto.getIsActive());
        if (dto.getName() != null) updateUser.setName(dto.getName());
        if (dto.getSecondName() != null) updateUser.setSecondName(dto.getSecondName());
        if (dto.getPatronymicName() != null) updateUser.setPatronymicName(dto.getPatronymicName());
        if (dto.getLastLogin() != null) updateUser.setLastLogin(dto.getLastLogin());

        User saved = userRepository.save(updateUser);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Integer id) {
        userRepository.deleteById(id);
        return ResponseEntity.ok("User deleted successfully!");
    }
}
