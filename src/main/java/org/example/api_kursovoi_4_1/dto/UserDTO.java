package org.example.api_kursovoi_4_1.dto;

import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class UserDTO {
    private Integer id;
    private String login;
    private String passwordHash;
    private Integer roleId;
    private Boolean isActive;
    private String name;
    private String secondName;
    private String patronymicName;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OffsetDateTime lastLogin;
}
