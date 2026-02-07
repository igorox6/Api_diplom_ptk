package org.example.api_kursovoi_4_1.controller;

import org.example.api_kursovoi_4_1.dto.LogAuthDTO;
import org.example.api_kursovoi_4_1.entity.LogAuth;
import org.example.api_kursovoi_4_1.entity.User;
import org.example.api_kursovoi_4_1.repository.LogAuthRepository;
import org.example.api_kursovoi_4_1.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/log-auths")
public class LogAuthController {

    private final LogAuthRepository logRepository;
    private final UserRepository userRepository;

    @Autowired
    public LogAuthController(LogAuthRepository logRepository, UserRepository userRepository) {
        this.logRepository = logRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addLog(@RequestBody LogAuthDTO dto) {
        try {
            LogAuth log = new LogAuth();
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            log.setUser(user);
            log.setIpAddress(dto.getIpAddress());
            log.setSuccess(dto.getSuccess());
            LogAuth savedLog = logRepository.save(log);

            Map<String, Object> response = new HashMap<>();
            response.put("status", 200);
            response.put("log", savedLog);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", 400);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping
    public ResponseEntity<Iterable<LogAuth>> getLogs() {
        return ResponseEntity.ok(logRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LogAuth> getLogById(@PathVariable Integer id) {
        LogAuth log = logRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Log not found with id: " + id));
        return ResponseEntity.ok(log);
    }

    @GetMapping("/list")
    public ResponseEntity<List<LogAuthDTO>> getLogsList() {
        List<LogAuthDTO> dtos = logRepository.findAll().stream()
                .map(log -> {
                    LogAuthDTO dto = new LogAuthDTO();
                    dto.setId(log.getId());
                    dto.setTimeAuth(log.getTimeAuth());
                    dto.setUserId(log.getUser().getId());
                    dto.setIpAddress(log.getIpAddress());
                    dto.setSuccess(log.getSuccess());
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LogAuth> updateLog(@PathVariable Integer id, @RequestBody LogAuthDTO dto) {
        LogAuth updateLog = logRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Log not found with id: " + id));

        if (dto.getUserId() != null) {
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            updateLog.setUser(user);
        }
        if (dto.getIpAddress() != null) updateLog.setIpAddress(dto.getIpAddress());
        if (dto.getSuccess() != null) updateLog.setSuccess(dto.getSuccess());

        LogAuth saved = logRepository.save(updateLog);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteLog(@PathVariable Integer id) {
        logRepository.deleteById(id);
        return ResponseEntity.ok("Log deleted successfully!");
    }
}
