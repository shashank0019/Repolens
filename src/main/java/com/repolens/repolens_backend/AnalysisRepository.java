
package com.repolens.repolens_backend;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalysisRepository
        extends JpaRepository<AnalysisEntity, Long> {

    Optional<AnalysisEntity> findByOwnerAndRepo(
            String owner,
            String repo
    );
}
