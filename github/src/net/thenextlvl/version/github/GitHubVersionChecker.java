package net.thenextlvl.version.github;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.thenextlvl.version.Version;
import net.thenextlvl.version.VersionChecker;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public abstract class GitHubVersionChecker<V extends Version> implements VersionChecker<Release, V> {
    private static final String API_URL = "https://api.github.com/repos/%s/%s/";
    private static final HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .build();
    private static final Gson gson = new Gson();

    private Set<Release> releases = new HashSet<>();

    private final String owner;
    private final String repository;

    /**
     * Constructs a {@code GitHubVersionChecker} object to interact with a specific GitHub repository.
     *
     * @param owner      the owner of the GitHub repository
     * @param repository the name of the GitHub repository
     */
    public GitHubVersionChecker(final String owner, final String repository) {
        this.owner = owner;
        this.repository = repository;
    }

    /**
     * Retrieves the owner of the repository.
     *
     * @return the owner's name as a String
     */
    public String getOwner() {
        return owner;
    }

    /**
     * Retrieves the name of the repository being checked.
     *
     * @return the repository name as a String
     */
    public String getRepository() {
        return repository;
    }

    @Override
    public CompletableFuture<V> retrieveLatestVersion() {
        return get("releases/latest").thenApply(response -> {
            final var release = gson.fromJson(response.body(), Release.class);
            releases.add(release);
            return release;
        }).thenApply(release -> parseVersion(release.tag()));
    }

    @Override
    public CompletableFuture<Set<V>> retrieveVersions() {
        return retrieveGitHubReleases().thenApply(versions -> versions.stream()
                .map(this::parseVersion)
                .collect(Collectors.toUnmodifiableSet()));
    }

    @Override
    public CompletableFuture<Optional<V>> retrieveLatestSupportedVersion() {
        return retrieveGitHubReleases().thenApply(versions -> versions.stream()
                .filter(this::isSupported)
                .map(this::parseVersion)
                .max(Version::compareTo));
    }

    @Override
    public Set<V> getSupportedVersions() {
        return releases.stream()
                .filter(this::isSupported)
                .map(this::parseVersion)
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public Set<V> getVersions() {
        return releases.stream()
                .map(this::parseVersion)
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public Optional<V> getLatestSupportedVersion() {
        return releases.stream()
                .filter(this::isSupported)
                .map(this::parseVersion)
                .max(Version::compareTo);
    }

    @Override
    public Optional<V> getLatestVersion() {
        return releases.stream()
                .map(this::parseVersion)
                .max(Version::compareTo);
    }

    @Override
    public V parseVersion(final Release version) {
        return parseVersion(version.tag());
    }

    public final CompletableFuture<Set<Release>> retrieveGitHubReleases() {
        return get("releases").thenApply(response ->
                releases = gson.fromJson(response.body(), new TypeToken<HashSet<Release>>() {
                }));
    }

    private CompletableFuture<HttpResponse<String>> get(final String path) {
        return client.sendAsync(HttpRequest.newBuilder()
                        .uri(URI.create(API_URL.formatted(getOwner(), getRepository()) + path))
                        .header("Accept", "application/vnd.github+json")
                        .build(),
                        HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) throw new IllegalStateException("""
                            Server responded with status code %s, are owner and repository correct (%s, %s)?
                            %s""".formatted(response.statusCode(), getOwner(), getRepository(), response.body()));
                    return response;
                });
    }
}
