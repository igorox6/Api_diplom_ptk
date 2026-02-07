package org.example.api_kursovoi_4_1.controller;

import org.example.api_kursovoi_4_1.dto.LogRegionalAdminChangeDTO;
import org.example.api_kursovoi_4_1.entity.LogRegionalAdminChange;
import org.example.api_kursovoi_4_1.entity.Model;
import org.example.api_kursovoi_4_1.entity.User;
import org.example.api_kursovoi_4_1.repository.LogRegionalAdminChangeRepository;
import org.example.api_kursovoi_4_1.repository.ModelRepository;
import org.example.api_kursovoi_4_1.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/log-regional-admin-changes")
public class LogRegionalAdminChangeController {

    private final LogRegionalAdminChangeRepository logRepository;
    private final UserRepository userRepository;
    private final ModelRepository modelRepository;

    @Autowired
    public LogRegionalAdminChangeController(LogRegionalAdminChangeRepository logRepository,
                                            UserRepository userRepository,
                                            ModelRepository modelRepository) {
        this.logRepository = logRepository;
        this.userRepository = userRepository;
        this.modelRepository = modelRepository;
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addLog(@RequestBody LogRegionalAdminChangeDTO dto) {
        try {
            LogRegionalAdminChange log = new LogRegionalAdminChange();
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            log.setUser(user);
            if (dto.getChangeFromModelId() != null) {
                Model fromModel = modelRepository.findById(dto.getChangeFromModelId())
                        .orElseThrow(() -> new RuntimeException("From Model not found"));
                log.setChangeFromModel(fromModel);
            }
            Model toModel = modelRepository.findById(dto.getChangeToModelId())
                    .orElseThrow(() -> new RuntimeException("To Model not found"));
            log.setChangeToModel(toModel);
            LogRegionalAdminChange savedLog = logRepository.save(log);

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
    public ResponseEntity<Iterable<LogRegionalAdminChange>> getLogs() {
        return ResponseEntity.ok(logRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LogRegionalAdminChange> getLogById(@PathVariable Integer id) {
        LogRegionalAdminChange log = logRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Log not found with id: " + id));
        return ResponseEntity.ok(log);
    }

    @GetMapping("/list")
    public ResponseEntity<List<LogRegionalAdminChangeDTO>> getLogsList() {
        List<LogRegionalAdminChangeDTO> dtos = logRepository.findAll().stream()
                .map(log -> {
                    LogRegionalAdminChangeDTO dto = new LogRegionalAdminChangeDTO();
                    dto.setId(log.getId());
                    dto.setUserId(log.getUser().getId());
                    dto.setChangeFromModelId(log.getChangeFromModel() != null ? log.getChangeFromModel().getId() : null);
                    dto.setChangeToModelId(log.getChangeToModel().getId());
                    dto.setTimeChange(log.getTimeChange());
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LogRegionalAdminChange> updateLog(@PathVariable Integer id, @RequestBody LogRegionalAdminChangeDTO dto) {
        LogRegionalAdminChange updateLog = logRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Log not found with id: " + id));

        if (dto.getUserId() != null) {
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            updateLog.setUser(user);
        }
        if (dto.getChangeFromModelId() != null) {
            Model fromModel = modelRepository.findById(dto.getChangeFromModelId())
                    .orElseThrow(() -> new RuntimeException("From Model not found"));
            updateLog.setChangeFromModel(fromModel);
        }
        if (dto.getChangeToModelId() != null) {
            Model toModel = modelRepository.findById(dto.getChangeToModelId())
                    .orElseThrow(() -> new RuntimeException("To Model not found"));
            updateLog.setChangeToModel(toModel);
        }

        LogRegionalAdminChange saved = logRepository.save(updateLog);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteLog(@PathVariable Integer id) {
        logRepository.deleteById(id);
        return ResponseEntity.ok("Log deleted successfully!");
    }
}
