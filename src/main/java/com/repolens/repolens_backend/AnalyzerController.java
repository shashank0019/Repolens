
package com.repolens.repolens_backend;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AnalyzerController {

    private final AnalyzerService analyzerService;
    private final GitHubApiService githubApiService;

    public AnalyzerController(
            AnalyzerService analyzerService,
            GitHubApiService githubApiService) {

        this.analyzerService = analyzerService;
        this.githubApiService = githubApiService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @PostMapping("/analyze")
    public Models.AnalysisResult analyze(
            @RequestBody Models.AnalyzeRequest request) {

        return analyzerService.analyze(request.repositoryUrl());
    }

    // Temporary endpoint to test GitHub API integration.
    @GetMapping("/github/repo")
    public Models.GithubRepo repo(
            @RequestParam String url) {

        Models.RepoRef ref = GitHubApiService.parseUrl(url);

        return githubApiService.getRepo(ref);
    }
}
