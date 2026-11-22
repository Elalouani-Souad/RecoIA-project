package com.recoia.user.repository;

import com.recoia.user.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    Optional<StudentProfile> findByUserId(Long userId); //recherche le profil associé à un utilisateur grâce à son identifiant.
}
