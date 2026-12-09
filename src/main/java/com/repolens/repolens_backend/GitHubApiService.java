
package com.repolens.repolens_backend;

import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GitHubApiService {

    private final RestClient client;

    private volatile int rateLimitRemaining = -1;

    private static final Pattern GITHUB_URL_PATTERN = Pattern.compile(
            "^https://github\\.com/([A-Za-z0-9][A-Za-z0-9-]{0,38})/([A-Za-z0-9._-]{1,100}?)(?:\\.git)?/?$"
    );

    public GitHubApiService(
            RestClient.Builder builder,
            @Value("${github.token:}") String token) {

        RestClient.Builder configuredBuilder = builder
                .baseUrl("https://api.github.com")
                .defaultHeader("Accept", "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28")
                .defaultHeader("User-Agent", "RepoLens");

        if (token != null && !token.isBlank()) {
            configuredBuilder.defaultHeader(
                    HttpHeaders.AUTHORIZATION,
                    "Bearer " + token.trim());
        }

        this.client = configuredBuilder.build();
    }

    public static Models.RepoRef parseUrl(String url) {

        if (url == null || url.isBlank() || url.length() > 200) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid GitHub repository URL");
        }

        Matcher matcher = GITHUB_URL_PATTERN.matcher(url.trim());

        if (!matcher.matches()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enter a valid HTTPS GitHub repository URL");
        }

        String owner = matcher.group(1);
        String repo = matcher.group(2);

        if (repo.equals(".") || repo.equals("..")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid repository name");
        }

        return new Models.RepoRef(owner, repo);
    }

    public Models.GithubRepo getRepo(Models.RepoRef ref) {

        if (ref == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Repository information is missing");
        }

        Models.GithubRepo repo = get(
                Models.GithubRepo.class,
                "/repos/{owner}/{repo}",
                ref.owner(),
                ref.name());

        if (repo == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "GitHub returned an empty response");
        }

        return repo;
    }

    private <T> T get(
            Class<T> responseType,
            String uriTemplate,
            Object... variables) {

        try {
            ResponseEntity<T> response = client.get()
                    .uri(uriTemplate, variables)
                    .retrieve()
                    .toEntity(responseType);

            String remaining = response.getHeaders()
                    .getFirst("X-RateLimit-Remaining");

            if (remaining != null) {
                rateLimitRemaining = Integer.parseInt(remaining);
            }

            return response.getBody();

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "GitHub repository not found");

        } catch (HttpClientErrorException.Unauthorized ex) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "GitHub authentication failed. Check the server token.");

        } catch (HttpClientErrorException.Forbidden ex) {

            if (isRateLimitExceeded(ex)) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "GitHub API rate limit exceeded. Try again later.");
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "GitHub denied the request");

        } catch (HttpServerErrorException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "GitHub service is temporarily unavailable");

        } catch (ResourceAccessException ex) {

            throw new ResponseStatusException(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "Could not connect to GitHub in time");

        } catch (RestClientResponseException ex) {

            if (ex.getStatusCode().value() == 429) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "GitHub API rate limit exceeded");
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "GitHub API request failed");
        }
    }

    private boolean isRateLimitExceeded(
            HttpClientErrorException.Forbidden ex) {

        String remaining = ex.getResponseHeaders() == null
                ? null
                : ex.getResponseHeaders()
                        .getFirst("X-RateLimit-Remaining");

        String reset = ex.getResponseHeaders() == null
                ? null
                : ex.getResponseHeaders()
                        .getFirst("X-RateLimit-Reset");

        if ("0".equals(remaining)) {
            return true;
        }

        if (reset != null) {
            try {
                return Instant.now().getEpochSecond()
                        < Long.parseLong(reset);
            } catch (NumberFormatException ignored) {
                return false;
            }
        }

        return false;
    }

    public int getRateLimitRemaining() {
        return rateLimitRemaining;
    }
}
