package org.example.api_kursovoi_4_1.dto;

import lombok.Data;
import org.example.api_kursovoi_4_1.enumtype.DisplayType;

@Data
public class UserSettingsBody {
    private Integer userId;
    private Integer modelBBoxId;
    private Integer modelKeypointsId;
    private DisplayType typeDisplay;
}
