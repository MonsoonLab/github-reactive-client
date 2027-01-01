package com.github.reactive.client.api;

import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.Branch;
import com.github.reactive.client.models.Commit;
import com.github.reactive.client.models.GitRef;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Branches of a repository.
 */
public class BranchApi extends ApiSupport {

    BranchApi(ReactiveHttpClient http, CacheManager cache) {
        super(http, cache);
    }

    /**
     * Lists the branches.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the branches
     */
    public Flux<Branch> list(String owner, String repo) {
        return list(repoPath(owner, repo, "branches"), Branch.class);
    }

    /**
     * Gets a branch with its latest commit.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param name name
     * @return the branch
     */
    public Mono<Branch> get(String owner, String repo, String name) {
        return cached(repoPath(owner, repo, "branches", name), Branch.class);
    }

    /**
     * Creates a branch.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param name name
     * @param sha SHA of the commit to start from
     * @return the new reference
     */
    public Mono<GitRef> create(String owner, String repo, String name, String sha) {
        Map<String, String> body = Map.of("ref", "refs/heads/" + name, "sha", sha);
        return repoWrite(owner, repo, http.post(repoPath(owner, repo, "git", "refs").toString(), body, GitRef.class));
    }

    /**
     * Creates a branch from the latest commit of another branch.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param name name
     * @param source name of the existing branch
     * @return the new reference
     */
    public Mono<GitRef> createFrom(String owner, String repo, String name, String source) {
        return http.get(repoPath(owner, repo, "branches", source).toString(), Branch.class)
                .flatMap(branch -> create(owner, repo, name, branch.getCommit().getSha()));
    }

    /**
     * Deletes a branch.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param name name
     * @return completes when the branch is deleted
     */
    public Mono<Void> delete(String owner, String repo, String name) {
        String path = repoPath(owner, repo, "git", "refs", "heads").subPath(name).toString();
        return repoWrite(owner, repo, http.delete(path));
    }

    /**
     * Renames a branch. GitHub updates the pull requests that use it.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param name name
     * @param newName new name
     * @return the renamed branch
     */
    public Mono<Branch> rename(String owner, String repo, String name, String newName) {
        String path = repoPath(owner, repo, "branches", name, "rename").toString();
        return repoWrite(owner, repo, http.post(path, Map.of("new_name", newName), Branch.class));
    }

    /**
     * Merges a branch or commit into a branch without a pull request.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param base branch to merge into
     * @param head branch or commit to merge
     * @param message commit message, or null for the default
     * @return the merge commit, or empty if there was nothing to merge
     */
    public Mono<Commit> merge(String owner, String repo, String base, String head, String message) {
        Map<String, Object> body = body("base", base, "head", head, "commit_message", message);
        return repoWrite(owner, repo, http.post(repoPath(owner, repo, "merges").toString(), body, Commit.class));
    }
}
