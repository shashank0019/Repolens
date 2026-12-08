
package com.repolens.repolens_backend;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class AnalyzerService {

    public Models.AnalysisResult analyze(String repositoryUrl) {

        Models.RepoInfo repoInfo = new Models.RepoInfo(
                "spring-projects",
                "spring-petclinic",
                "A sample Spring Boot application",
                repositoryUrl,
                8000
        );

        List<String> languages = List.of("Java", "HTML", "CSS");

        List<Models.Detection> detections = List.of(
                new Models.Detection(
                        "Spring Boot",
                        "Framework",
                        "pom.xml"
                ),
                new Models.Detection(
                        "Maven",
                        "Build Tool",
                        "pom.xml"
                )
        );

        List<String> warnings = List.of();

        return new Models.AnalysisResult(
                repoInfo,
                languages,
                detections,
                warnings
        );
    }
}
