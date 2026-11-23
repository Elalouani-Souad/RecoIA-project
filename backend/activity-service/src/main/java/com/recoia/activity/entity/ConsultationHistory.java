package com.recoia.activity.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consultation_history")
public class ConsultationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long formationId;

    @Column(nullable = false)
    private LocalDateTime consultedAt;

    public ConsultationHistory() {
    }

    public ConsultationHistory(Long userId, Long formationId) {
        this.userId = userId;
        this.formationId = formationId;
        this.consultedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getFormationId() {
        return formationId;
    }

    public LocalDateTime getConsultedAt() {
        return consultedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setFormationId(Long formationId) {
        this.formationId = formationId;
    }

    public void setConsultedAt(LocalDateTime consultedAt) {
        this.consultedAt = consultedAt;
    }
}
// Cette entité va enregistrer chaque fois qu'un étudiant consulte une formation.