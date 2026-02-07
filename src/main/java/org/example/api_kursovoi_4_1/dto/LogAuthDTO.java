package org.example.api_kursovoi_4_1.dto;

import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class LogAuthDTO {
    private Integer id;
    private OffsetDateTime timeAuth;
    private Integer userId;
    private String ipAddress;
    private Boolean success;
}
