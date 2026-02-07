package org.example.api_kursovoi_4_1.dto;

import lombok.Data;

@Data
public class LogRegionalAdminChangeBody {
    private Integer userId;
    private Integer changeFromModelId;
    private Integer changeToModelId;
}
