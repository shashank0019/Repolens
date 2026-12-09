
package com.repolens.repolens_backend;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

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

    // Identifies a GitHub repository
    public record RepoRef(
            String owner,
            String name
    ) {
    }

    // Repository information received from GitHub
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GithubRepo(

            @JsonProperty("full_name")
            String fullName,

            String description,

            @JsonProperty("html_url")
            String htmlUrl,

            @JsonProperty("default_branch")
            String defaultBranch,

            @JsonProperty("stargazers_count")
            int stars,

            @JsonProperty("forks_count")
            int forks,

            @JsonProperty("open_issues_count")
            int openIssues,

            @JsonProperty("pushed_at")
            String pushedAt,

            String language,
            boolean fork,
            boolean archived,

            License license
    ) {

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record License(
                @JsonProperty("spdx_id")
                String spdxId,
                String name
        ) {
        }
    }
}
