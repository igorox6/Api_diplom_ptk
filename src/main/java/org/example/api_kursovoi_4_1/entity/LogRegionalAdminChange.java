package org.example.api_kursovoi_4_1.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;

@Entity
@Table(name = "log_regional_admin_change")
@Getter
@Setter
public class LogRegionalAdminChange {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "change_from_model_id")
    private Model changeFromModel;

    @ManyToOne
    @JoinColumn(name = "change_to_model_id", nullable = false)
    private Model changeToModel;

    @Column(name = "time_change", nullable = false)
    private OffsetDateTime timeChange = OffsetDateTime.now();
}
