package org.example.api_kursovoi_4_1.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.api_kursovoi_4_1.enumtype.ModelType;

import java.time.OffsetDateTime;

@Entity
@Table(name = "models")
@Getter
@Setter
public class Model {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ModelType type;

    @Column(name = "version", nullable = false)
    private Short version;

    @Column(name = "loss", nullable = false)
    private Float loss;

    @Column(name = "model", nullable = false)
    private byte[] modelData;

    @Column(name = "comment")
    private String comment;

    @Column(name = "size", nullable = false)
    private Long size;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();
}
