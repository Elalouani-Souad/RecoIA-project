package com.recoia.catalog.repository;

import com.recoia.catalog.entity.ImportBatch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportBatchRepository extends JpaRepository<ImportBatch, Long> {

}

//Ce Repository permet de consulter et gérer l'historique des imports CSV.