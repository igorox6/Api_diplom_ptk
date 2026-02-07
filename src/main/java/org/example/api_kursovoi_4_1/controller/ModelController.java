package org.example.api_kursovoi_4_1.controller;

import org.example.api_kursovoi_4_1.dto.ModelDTO;
import org.example.api_kursovoi_4_1.entity.Model;
import org.example.api_kursovoi_4_1.repository.ModelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/models")
public class ModelController {

    private final ModelRepository modelRepository;

    @Autowired
    public ModelController(ModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addModel(@RequestBody ModelDTO dto) {
        try {
            Model model = new Model();
            model.setType(dto.getType());
            model.setVersion(dto.getVersion());
            model.setLoss(dto.getLoss());
            model.setModelData(dto.getModelData());
            model.setComment(dto.getComment());
            model.setSize(dto.getSize());
            Model savedModel = modelRepository.save(model);

            Map<String, Object> response = new HashMap<>();
            response.put("status", 200);
            response.put("model", savedModel);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", 400);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping
    public ResponseEntity<Iterable<Model>> getModels() {
        return ResponseEntity.ok(modelRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Model> getModelById(@PathVariable Integer id) {
        Model model = modelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Model not found with id: " + id));
        return ResponseEntity.ok(model);
    }

    @GetMapping("/list")
    public ResponseEntity<List<ModelDTO>> getModelsList() {
        List<ModelDTO> modelDTOs = modelRepository.findAll().stream()
                .map(m -> {
                    ModelDTO dto = new ModelDTO();
                    dto.setId(m.getId());
                    dto.setType(m.getType());
                    dto.setVersion(m.getVersion());
                    dto.setLoss(m.getLoss());
                    dto.setModelData(m.getModelData());
                    dto.setComment(m.getComment());
                    dto.setSize(m.getSize());
                    dto.setCreatedAt(m.getCreatedAt());
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(modelDTOs);
    }
    @GetMapping("/infoAll")
    public ResponseEntity<List<Map<String, Object>>> getModelsInfo() {
        List<Map<String, Object>> modelsInfo = modelRepository.findAll().stream()
                .map(model -> {
                    Map<String, Object> info = new HashMap<>();
                    info.put("id", model.getId());
                    info.put("type", model.getType());
                    info.put("version", model.getVersion());
                    info.put("loss", model.getLoss());
                    info.put("comment", model.getComment());
                    info.put("size", model.getSize());
                    info.put("createdAt", model.getCreatedAt());
                    return info;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(modelsInfo);
    }
    @GetMapping("/info")
    public ResponseEntity<List<Map<String, Object>>> getModelsInfoFromView() {
        List<Object[]> results = modelRepository.findAllInfoFromView();
        List<Map<String, Object>> modelsInfo = results.stream()
                .map(row -> {
                    Map<String, Object> info = new HashMap<>();
                    info.put("id", row[0]);       // Integer
                    info.put("type", row[1]);      // String (от enum)
                    info.put("version", row[2]);   // Short
                    info.put("loss", row[3]);      // Float
                    info.put("comment", row[4]);   // String
                    info.put("size", row[5]);      // Long
                    info.put("createdAt", row[6]); // OffsetDateTime (или Timestamp, в зависимости от БД)
                    return info;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(modelsInfo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Model> updateModel(@PathVariable Integer id, @RequestBody ModelDTO dto) {
        Model updateModel = modelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Model not found with id: " + id));

        if (dto.getType() != null) updateModel.setType(dto.getType());
        if (dto.getVersion() != null) updateModel.setVersion(dto.getVersion());
        if (dto.getLoss() != null) updateModel.setLoss(dto.getLoss());
        if (dto.getModelData() != null) updateModel.setModelData(dto.getModelData());
        if (dto.getComment() != null) updateModel.setComment(dto.getComment());
        if (dto.getSize() != null) updateModel.setSize(dto.getSize());

        Model saved = modelRepository.save(updateModel);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteModel(@PathVariable Integer id) {
        modelRepository.deleteById(id);
        return ResponseEntity.ok("Model deleted successfully!");
    }
}
