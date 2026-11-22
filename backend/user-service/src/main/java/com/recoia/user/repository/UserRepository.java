package com.recoia.user.repository;

import com.recoia.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email); //recherche un utilisateur à partir de son email.

    boolean existsByEmail(String email); //vérifie si un email existe déjà dans la base.
}
