package org.example.api_kursovoi_4_1.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.api_kursovoi_4_1.enumtype.DisplayType;

import java.time.OffsetDateTime;

@Entity
@Table(name = "user_settings")
@Getter
@Setter
public class UserSettings {
    @Id
    @Column(name = "user_id")
    private Integer userId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "model_bbox_id")
    private Model modelBBox;

    @ManyToOne
    @JoinColumn(name = "model_keypoints_id")
    private Model modelKeypoints;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_display", nullable = false)
    private DisplayType typeDisplay = DisplayType.ALL;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();
}
