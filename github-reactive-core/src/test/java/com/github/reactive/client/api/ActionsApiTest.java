package com.github.reactive.client.api;

import com.github.reactive.client.testing.ApiTestBase;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ActionsApiTest extends ApiTestBase {

    @Test
    void listsWorkflows() {
        var result = list(client.actions().listWorkflows("o", "r"), "/repos/o/r/actions/workflows",
                "{\"workflows\":[{\"name\":\"CI\"}]}");
        assertEquals("CI", result.get(0).getName());
    }

    @Test
    void getsWorkflow() {
        var result = call(client.actions().getWorkflow("o", "r", "ci.yml"), "GET /repos/o/r/actions/workflows/ci.yml",
                "{\"name\":\"CI\"}");
        assertEquals("CI", result.getName());
    }

    @Test
    void dispatchesWorkflow() {
        run(client.actions().dispatchWorkflow("o", "r", "ci.yml", "main", Map.of("env", "prod")),
                "POST /repos/o/r/actions/workflows/ci.yml/dispatches",
                "{\"ref\":\"main\",\"inputs\":{\"env\":\"prod\"}}");
    }

    @Test
    void listsRuns() {
        var result = list(client.actions().listRuns("o", "r"), "/repos/o/r/actions/runs",
                "{\"total_count\":1,\"workflow_runs\":[{\"id\":3,\"status\":\"completed\"}]}");
        assertEquals(3L, result.get(0).getId());
    }

    @Test
    void listsRunsOfWorkflow() {
        var result = list(client.actions().listRuns("o", "r", "ci.yml", "main", null),
                "/repos/o/r/actions/workflows/ci.yml/runs?branch=main",
                "{\"total_count\":1,\"workflow_runs\":[{\"id\":3,\"status\":\"completed\"}]}");
        assertEquals("completed", result.get(0).getStatus());
    }

    @Test
    void getsRun() {
        var result = call(client.actions().getRun("o", "r", 3L), "GET /repos/o/r/actions/runs/3",
                "{\"id\":3,\"conclusion\":\"success\"}");
        assertEquals("success", result.getConclusion());
    }

    @Test
    void listsJobs() {
        var result = list(client.actions().listJobs("o", "r", 3L), "/repos/o/r/actions/runs/3/jobs",
                "{\"jobs\":[{\"steps\":[{\"name\":\"build\"}]}]}");
        assertEquals("build", result.get(0).getSteps().get(0).getName());
    }

    @Test
    void cancelsRun() {
        run(client.actions().cancelRun("o", "r", 3L), "POST /repos/o/r/actions/runs/3/cancel");
    }

    @Test
    void reruns() {
        run(client.actions().rerun("o", "r", 3L), "POST /repos/o/r/actions/runs/3/rerun");
    }

    @Test
    void rerunsFailedJobs() {
        run(client.actions().rerunFailedJobs("o", "r", 3L), "POST /repos/o/r/actions/runs/3/rerun-failed-jobs");
    }

    @Test
    void downloadsLogs() {
        stub("GET /repos/o/r/actions/runs/3/logs", json(200, "abc"));
        assertArrayEquals(new byte[] {97, 98, 99}, client.actions().downloadLogs("o", "r", 3L).block());
    }

    @Test
    void listsArtifacts() {
        var result = list(client.actions().listArtifacts("o", "r", 3L), "/repos/o/r/actions/runs/3/artifacts",
                "{\"artifacts\":[{\"name\":\"dist\"}]}");
        assertEquals("dist", result.get(0).getName());
    }

    @Test
    void downloadsArtifact() {
        stub("GET /repos/o/r/actions/artifacts/4/zip", json(200, "abc"));
        assertArrayEquals(new byte[] {97, 98, 99}, client.actions().downloadArtifact("o", "r", 4L).block());
    }
}
