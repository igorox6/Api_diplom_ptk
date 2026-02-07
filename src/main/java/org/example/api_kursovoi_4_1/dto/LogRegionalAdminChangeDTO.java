package org.example.api_kursovoi_4_1.dto;

import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class LogRegionalAdminChangeDTO {
    private Integer id;
    private Integer userId;
    private Integer changeFromModelId;
    private Integer changeToModelId;
    private OffsetDateTime timeChange;
}
