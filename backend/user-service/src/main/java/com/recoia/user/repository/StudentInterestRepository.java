package com.recoia.user.repository;

import com.recoia.user.entity.StudentInterest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentInterestRepository extends JpaRepository<StudentInterest, Long> {

    List<StudentInterest> findByStudentId(Long studentId); //récupère toutes les catégories sélectionnées par un étudiant.

    void deleteByStudentId(Long studentId); //supprime ses anciennes sélections, utile lorsqu'il modifie ses centres d'intérêt.
}
