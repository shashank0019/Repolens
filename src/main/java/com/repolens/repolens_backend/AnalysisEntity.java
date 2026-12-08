
package com.repolens.repolens_backend;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "repository_analysis",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"owner", "repo"})
    }
)
public class AnalysisEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String owner;

    private String repo;

    private String primaryLanguage;

    private LocalDateTime analyzedAt;

    private String resultJson;

    public AnalysisEntity() {
    }
}
