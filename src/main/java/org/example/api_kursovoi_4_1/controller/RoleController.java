package org.example.api_kursovoi_4_1.controller;

import org.example.api_kursovoi_4_1.dto.RoleDTO;
import org.example.api_kursovoi_4_1.entity.Role;
import org.example.api_kursovoi_4_1.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/roles")
public class RoleController {

    private final RoleRepository roleRepository;

    @Autowired
    public RoleController(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addRole(@RequestBody RoleDTO request) {
        try {
            Role role = new Role();
            role.setName(request.getName());
            role.setDescription(request.getDescription());
            Role savedRole = roleRepository.save(role);

            Map<String, Object> response = new HashMap<>();
            response.put("status", 200);
            response.put("role", savedRole);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", 400);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping
    public ResponseEntity<Iterable<Role>> getRoles() {
        return ResponseEntity.ok(roleRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Role> getRoleById(@PathVariable Integer id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with id: " + id));
        return ResponseEntity.ok(role);
    }

    @GetMapping("/list")
    public ResponseEntity<List<RoleDTO>> getRolesList() {
        List<RoleDTO> roleDTOs = roleRepository.findAll().stream()
                .map(role -> {
                    RoleDTO dto = new RoleDTO();
                    dto.setId(role.getId());
                    dto.setName(role.getName());
                    dto.setDescription(role.getDescription());
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(roleDTOs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Role> updateRole(@PathVariable Integer id, @RequestBody RoleDTO dto) {
        Role updateRole = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with id: " + id));

        if (dto.getName() != null) updateRole.setName(dto.getName());
        if (dto.getDescription() != null) updateRole.setDescription(dto.getDescription());

        Role saved = roleRepository.save(updateRole);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRole(@PathVariable Integer id) {
        roleRepository.deleteById(id);
        return ResponseEntity.ok("Role deleted successfully!");
    }
}
