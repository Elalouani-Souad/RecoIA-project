package com.recoia.user.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "student_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "education_level", length = 50)
    private String educationLevel;

    @Column(name = "field_of_study", length = 100)
    private String fieldOfStudy;
}
// séparer les informations du compte utilisateur des informations spécifiques à son profil étudiant.