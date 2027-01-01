package com.github.reactive.client.api;

import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ApiPath;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.Content;
import com.github.reactive.client.models.FileCommit;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/**
 * Files and directories of a repository.
 */
public class ContentApi extends ApiSupport {

    ContentApi(ReactiveHttpClient http, CacheManager cache) {
        super(http, cache);
    }

    /**
     * Gets a file with its metadata. Read its text with {@link Content#decodeText()}.
     * Use {@link #getDirectoryContents} for a directory and {@link #download} for a file over 1 MB.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param path path within the repository
     * @param ref branch, tag or commit SHA, or null for the default branch
     * @return the file
     */
    public Mono<Content> getContents(String owner, String repo, String path, String ref) {
        return cached(contents(owner, repo, path).query("ref", ref), Content.class);
    }

    /**
     * Gets the text of a file, which must be encoded as UTF-8.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param path path within the repository
     * @param ref branch, tag or commit SHA, or null for the default branch
     * @return the text
     */
    public Mono<String> getText(String owner, String repo, String path, String ref) {
        return download(owner, repo, path, ref).map(bytes -> new String(bytes, StandardCharsets.UTF_8));
    }

    /**
     * Downloads a file of up to 100 MB.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param path path within the repository
     * @param ref branch, tag or commit SHA, or null for the default branch
     * @return the bytes of the file
     */
    public Mono<byte[]> download(String owner, String repo, String path, String ref) {
        return http.getRawContent(contents(owner, repo, path).query("ref", ref).toString());
    }

    /**
     * Lists the entries of a directory. GitHub returns at most 1000.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param path path of the directory; an empty string means the root
     * @param ref branch, tag or commit SHA, or null for the default branch
     * @return the entries, without their content
     */
    public Flux<Content> getDirectoryContents(String owner, String repo, String path, String ref) {
        return list(contents(owner, repo, path).query("ref", ref), Content.class);
    }

    /**
     * Gets the README of a repository, wherever it is stored.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param ref branch, tag or commit SHA, or null for the default branch
     * @return the README
     */
    public Mono<Content> getReadme(String owner, String repo, String ref) {
        return cached(repoPath(owner, repo, "readme").query("ref", ref), Content.class);
    }

    /**
     * Creates a text file. It fails if the file exists.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param path path within the repository
     * @param message commit message
     * @param content new content of the file
     * @param branch branch to commit to, or null for the default branch
     * @return the result
     */
    public Mono<FileCommit> createFile(String owner, String repo, String path, String message, String content,
                                       String branch) {
        return putFile(owner, repo, path, message, content.getBytes(StandardCharsets.UTF_8), null, branch);
    }

    /**
     * Replaces the content of a text file.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param path path within the repository
     * @param message commit message
     * @param content new content of the file
     * @param sha blob SHA of the version being replaced, from {@link Content#getSha()}
     * @param branch branch to commit to, or null for the default branch
     * @return the result
     */
    public Mono<FileCommit> updateFile(String owner, String repo, String path, String message, String content,
                                       String sha, String branch) {
        return putFile(owner, repo, path, message, content.getBytes(StandardCharsets.UTF_8), sha, branch);
    }

    /**
     * Creates or replaces a file of any kind.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param path path within the repository
     * @param message commit message
     * @param content new content of the file
     * @param sha blob SHA of the version being replaced, or null to create the file
     * @param branch branch to commit to, or null for the default branch
     * @return the result
     */
    public Mono<FileCommit> putFile(String owner, String repo, String path, String message, byte[] content, String sha,
                                    String branch) {
        Map<String, Object> body = body("message", message,
                "content", Base64.getEncoder().encodeToString(content), "sha", sha, "branch", branch);
        return repoWrite(owner, repo, http.put(contents(owner, repo, path).toString(), body, FileCommit.class));
    }

    /**
     * Creates a text file, or replaces it if it exists. This looks up the current SHA for you.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param path path within the repository
     * @param message commit message
     * @param content new content of the file
     * @param branch branch to commit to, or null for the default branch
     * @return the result
     */
    public Mono<FileCommit> saveFile(String owner, String repo, String path, String message, String content,
                                     String branch) {
        String current = contents(owner, repo, path).query("ref", branch).toString();
        return http.get(current, Content.class)
                .map(Content::getSha)
                .onErrorResume(ReactiveHttpClient.NotFoundException.class, e -> Mono.empty())
                .flatMap(sha -> updateFile(owner, repo, path, message, content, sha, branch))
                .switchIfEmpty(Mono.defer(() -> createFile(owner, repo, path, message, content, branch)));
    }

    /**
     * Deletes a file.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param path path within the repository
     * @param message commit message
     * @param sha blob SHA of the file, from {@link Content#getSha()}
     * @param branch branch to commit to, or null for the default branch
     * @return the result
     */
    public Mono<FileCommit> deleteFile(String owner, String repo, String path, String message, String sha,
                                       String branch) {
        Map<String, Object> body = body("message", message, "sha", sha, "branch", branch);
        return repoWrite(owner, repo, http.delete(contents(owner, repo, path).toString(), body, FileCommit.class));
    }

    private static ApiPath contents(String owner, String repo, String path) {
        return repoPath(owner, repo, "contents").subPath(path);
    }
}
