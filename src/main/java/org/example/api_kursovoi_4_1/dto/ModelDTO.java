package org.example.api_kursovoi_4_1.dto;

import lombok.Data;
import org.example.api_kursovoi_4_1.enumtype.ModelType;

import java.time.OffsetDateTime;

@Data
public class ModelDTO {
    private Integer id;
    private ModelType type;
    private Short version;
    private Float loss;
    private byte[] modelData;
    private String comment;
    private Long size;
    private OffsetDateTime createdAt;
}
