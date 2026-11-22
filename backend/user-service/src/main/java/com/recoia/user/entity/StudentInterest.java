package com.recoia.user.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "student_interests",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"student_id", "category_id"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentInterest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;
}
// un étudiant peut sélectionner plusieurs catégories de formations qui l'intéressent.