package org.example.api_kursovoi_4_1.dto;

import lombok.Data;

@Data
public class LogAuthBody {
    private Integer userId;
    private String ipAddress;
    private Boolean success;
}
