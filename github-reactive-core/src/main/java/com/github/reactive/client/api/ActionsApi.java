package com.github.reactive.client.api;

import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ApiPath;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.Artifact;
import com.github.reactive.client.models.Workflow;
import com.github.reactive.client.models.WorkflowJob;
import com.github.reactive.client.models.WorkflowRun;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * GitHub Actions workflows, runs, jobs and artifacts. Responses are never cached, because runs change all the time.
 */
public class ActionsApi extends ApiSupport {

    ActionsApi(ReactiveHttpClient http, CacheManager cache) {
        super(http, cache);
    }

    /**
     * Lists the workflows of a repository.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the workflows
     */
    public Flux<Workflow> listWorkflows(String owner, String repo) {
        return http.getAll(repoPath(owner, repo, "actions", "workflows").toString(), "workflows", Workflow.class);
    }

    /**
     * Gets a workflow.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param workflow id or file name of the workflow, such as {@code ci.yml}
     * @return the workflow
     */
    public Mono<Workflow> getWorkflow(String owner, String repo, String workflow) {
        return http.get(repoPath(owner, repo, "actions", "workflows", workflow).toString(), Workflow.class);
    }

    /**
     * Starts a workflow that has a {@code workflow_dispatch} trigger.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param workflow id or file name of the workflow, such as {@code ci.yml}
     * @param ref branch or tag to run on
     * @param inputs inputs of the workflow, or null
     * @return completes when GitHub has accepted the request; the run starts a moment later
     */
    public Mono<Void> dispatchWorkflow(String owner, String repo, String workflow, String ref,
                                       Map<String, Object> inputs) {
        String path = repoPath(owner, repo, "actions", "workflows", workflow, "dispatches").toString();
        return http.post(path, body("ref", ref, "inputs", inputs), Void.class);
    }

    /**
     * Lists the runs of all workflows, newest first.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the runs
     */
    public Flux<WorkflowRun> listRuns(String owner, String repo) {
        return runs(repoPath(owner, repo, "actions", "runs"));
    }

    /**
     * Lists the runs of one workflow that match filters, newest first.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param workflow id or file name of the workflow, such as {@code ci.yml}
     * @param branch branch, or null
     * @param status status or conclusion, such as {@code in_progress} or {@code failure}, or null
     * @return the runs
     */
    public Flux<WorkflowRun> listRuns(String owner, String repo, String workflow, String branch, String status) {
        return runs(repoPath(owner, repo, "actions", "workflows", workflow, "runs")
                .query("branch", branch).query("status", status));
    }

    /**
     * Gets a workflow run.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param runId id of the workflow run
     * @return the run
     */
    public Mono<WorkflowRun> getRun(String owner, String repo, Long runId) {
        return http.get(run(owner, repo, runId).toString(), WorkflowRun.class);
    }

    /**
     * Lists the jobs of the latest attempt of a run.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param runId id of the workflow run
     * @return the jobs
     */
    public Flux<WorkflowJob> listJobs(String owner, String repo, Long runId) {
        return http.getAll(run(owner, repo, runId).subPath("jobs").toString(), "jobs", WorkflowJob.class);
    }

    /**
     * Cancels a run.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param runId id of the workflow run
     * @return completes when GitHub has accepted the request
     */
    public Mono<Void> cancelRun(String owner, String repo, Long runId) {
        return http.post(run(owner, repo, runId).subPath("cancel").toString(), null, Void.class);
    }

    /**
     * Runs all jobs of a run again.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param runId id of the workflow run
     * @return completes when GitHub has accepted the request
     */
    public Mono<Void> rerun(String owner, String repo, Long runId) {
        return http.post(run(owner, repo, runId).subPath("rerun").toString(), null, Void.class);
    }

    /**
     * Runs the failed jobs of a run again.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param runId id of the workflow run
     * @return completes when GitHub has accepted the request
     */
    public Mono<Void> rerunFailedJobs(String owner, String repo, Long runId) {
        return http.post(run(owner, repo, runId).subPath("rerun-failed-jobs").toString(), null, Void.class);
    }

    /**
     * Downloads the logs of a run into memory.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param runId id of the workflow run
     * @return the bytes of a zip archive
     */
    public Mono<byte[]> downloadLogs(String owner, String repo, Long runId) {
        return http.getBytes(run(owner, repo, runId).subPath("logs").toString());
    }

    /**
     * Lists the artifacts of a run.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param runId id of the workflow run
     * @return the artifacts
     */
    public Flux<Artifact> listArtifacts(String owner, String repo, Long runId) {
        return http.getAll(run(owner, repo, runId).subPath("artifacts").toString(), "artifacts", Artifact.class);
    }

    /**
     * Downloads an artifact into memory.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param artifactId id of the artifact
     * @return the bytes of a zip archive
     */
    public Mono<byte[]> downloadArtifact(String owner, String repo, Long artifactId) {
        return http.getBytes(repoPath(owner, repo, "actions", "artifacts", artifactId, "zip").toString());
    }

    private Flux<WorkflowRun> runs(ApiPath path) {
        return http.getAll(path.toString(), "workflow_runs", WorkflowRun.class);
    }

    private static ApiPath run(String owner, String repo, Long runId) {
        return repoPath(owner, repo, "actions", "runs", runId);
    }
}
