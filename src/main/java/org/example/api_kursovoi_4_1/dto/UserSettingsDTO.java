package org.example.api_kursovoi_4_1.dto;

import lombok.Data;
import org.example.api_kursovoi_4_1.enumtype.DisplayType;

import java.time.OffsetDateTime;

@Data
public class UserSettingsDTO {
    private Integer userId;
    private Integer modelBBoxId;
    private Integer modelKeypointsId;
    private DisplayType typeDisplay;
    private OffsetDateTime updatedAt;
}
