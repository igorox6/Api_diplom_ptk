package org.example.api_kursovoi_4_1.controller;

import org.example.api_kursovoi_4_1.dto.UserSettingsDTO;
import org.example.api_kursovoi_4_1.entity.Model;
import org.example.api_kursovoi_4_1.entity.User;
import org.example.api_kursovoi_4_1.entity.UserSettings;
import org.example.api_kursovoi_4_1.repository.ModelRepository;
import org.example.api_kursovoi_4_1.repository.UserRepository;
import org.example.api_kursovoi_4_1.repository.UserSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user-settings")
public class UserSettingsController {

    private final UserSettingsRepository settingsRepository;
    private final UserRepository userRepository;
    private final ModelRepository modelRepository;

    @Autowired
    public UserSettingsController(UserSettingsRepository settingsRepository,
                                  UserRepository userRepository,
                                  ModelRepository modelRepository) {
        this.settingsRepository = settingsRepository;
        this.userRepository = userRepository;
        this.modelRepository = modelRepository;
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addSettings(@RequestBody UserSettingsDTO dto) {
        try {
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            UserSettings settings = new UserSettings();
            settings.setUser(user);
            if (dto.getModelBBoxId() != null) {
                Model bbox = modelRepository.findById(dto.getModelBBoxId())
                        .orElseThrow(() -> new RuntimeException("BBox Model not found"));
                settings.setModelBBox(bbox);
            }
            if (dto.getModelKeypointsId() != null) {
                Model keypoints = modelRepository.findById(dto.getModelKeypointsId())
                        .orElseThrow(() -> new RuntimeException("Keypoints Model not found"));
                settings.setModelKeypoints(keypoints);
            }
            if (dto.getTypeDisplay() != null) settings.setTypeDisplay(dto.getTypeDisplay());
            UserSettings savedSettings = settingsRepository.save(settings);

            Map<String, Object> response = new HashMap<>();
            response.put("status", 200);
            response.put("settings", savedSettings);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", 400);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping
    public ResponseEntity<Iterable<UserSettings>> getSettings() {
        return ResponseEntity.ok(settingsRepository.findAll());
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserSettings> getSettingsByUserId(@PathVariable Integer userId) {
        UserSettings settings = settingsRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Settings not found for user id: " + userId));
        return ResponseEntity.ok(settings);
    }

    @GetMapping("/list")
    public ResponseEntity<List<UserSettingsDTO>> getSettingsList() {
        List<UserSettingsDTO> dtos = settingsRepository.findAll().stream()
                .map(settings -> {
                    UserSettingsDTO dto = new UserSettingsDTO();
                    dto.setUserId(settings.getUserId());
                    dto.setModelBBoxId(settings.getModelBBox() != null ? settings.getModelBBox().getId() : null);
                    dto.setModelKeypointsId(settings.getModelKeypoints() != null ? settings.getModelKeypoints().getId() : null);
                    dto.setTypeDisplay(settings.getTypeDisplay());
                    dto.setUpdatedAt(settings.getUpdatedAt());
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserSettings> updateSettings(@PathVariable Integer userId, @RequestBody UserSettingsDTO dto) {
        UserSettings updateSettings = settingsRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Settings not found for user id: " + userId));

        if (dto.getModelBBoxId() != null) {
            Model bbox = modelRepository.findById(dto.getModelBBoxId())
                    .orElseThrow(() -> new RuntimeException("BBox Model not found"));
            updateSettings.setModelBBox(bbox);
        }
        if (dto.getModelKeypointsId() != null) {
            Model keypoints = modelRepository.findById(dto.getModelKeypointsId())
                    .orElseThrow(() -> new RuntimeException("Keypoints Model not found"));
            updateSettings.setModelKeypoints(keypoints);
        }
        if (dto.getTypeDisplay() != null) updateSettings.setTypeDisplay(dto.getTypeDisplay());

        UserSettings saved = settingsRepository.save(updateSettings);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<String> deleteSettings(@PathVariable Integer userId) {
        settingsRepository.deleteById(userId);
        return ResponseEntity.ok("Settings deleted successfully!");
    }
}
