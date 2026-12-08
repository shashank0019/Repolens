
package com.repolens.repolens_backend;

import java.util.List;

public final class Models {

    private Models() {
    }

    // Data received from the frontend
    public record AnalyzeRequest(String repositoryUrl) {
    }

    // Basic GitHub repository information
    public record RepoInfo(
            String owner,
            String name,
            String description,
            String url,
            int stars
    ) {
    }

    // One detected technology
    public record Detection(
            String name,
            String category,
            String evidence
    ) {
    }

    // Complete analysis response
    public record AnalysisResult(
            RepoInfo repository,
            List<String> languages,
            List<Detection> detections,
            List<String> warnings
    ) {
    }
}
