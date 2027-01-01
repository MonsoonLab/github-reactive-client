package com.github.reactive.client.api;

import com.github.reactive.client.testing.ApiTestBase;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IssueApiTest extends ApiTestBase {

    @Test
    void gets() {
        var result = call(client.issues().get("o", "r", 7), "GET /repos/o/r/issues/7",
                "{\"number\":7,\"title\":\"t\",\"state\":\"open\"}");
        assertEquals("t", result.getTitle());
    }

    @Test
    void listsAndRecognizesPullRequests() {
        var issues = list(client.issues().list("o", "r"), "/repos/o/r/issues",
                "[{\"number\":1},{\"number\":2,\"pull_request\":{\"url\":\"u\"}}]");
        assertFalse(issues.get(0).isPullRequest());
        assertTrue(issues.get(1).isPullRequest());
    }

    @Test
    void listsWithFilterMap() {
        var result = list(client.issues().list("o", "r", Map.of("assignee", "a b")), "/repos/o/r/issues?assignee=a%20b",
                "[{\"number\":7,\"title\":\"t\",\"state\":\"open\"}]");
        assertEquals(7, result.get(0).getNumber());
    }

    @Test
    void listsWithoutFilterMap() {
        var result = list(client.issues().list("o", "r", null), "/repos/o/r/issues",
                "[{\"number\":7,\"title\":\"t\",\"state\":\"open\"}]");
        assertEquals(7, result.get(0).getNumber());
    }

    @Test
    void listsWithFilters() {
        var result = list(client.issues().listForRepository("o", "r", "open", "good first issue,bug", "created",
                "desc"), "/repos/o/r/issues?state=open&labels=good%20first%20issue%2Cbug&sort=created&direction=desc",
                "[{\"number\":7,\"title\":\"t\",\"state\":\"open\"}]");
        assertEquals(7, result.get(0).getNumber());
    }

    @Test
    void listsForAuthenticatedUser() {
        var result = list(client.issues().listForAuthenticatedUser("all", "open", "bug", "created", "asc"),
                "/issues?filter=all&state=open&labels=bug&sort=created&direction=asc",
                "[{\"number\":7,\"title\":\"t\",\"state\":\"open\"}]");
        assertEquals(7, result.get(0).getNumber());
    }

    @Test
    void creates() {
        var result = send(client.issues().create("o", "r", "t", null),
                "POST /repos/o/r/issues", "{\"title\":\"t\"}",
                "{\"number\":7,\"title\":\"t\",\"state\":\"open\"}");
        assertEquals(7, result.getNumber());
    }

    @Test
    void createsFromMap() {
        var result = send(client.issues().create("o", "r", Map.of("title", "t", "labels", List.of("bug"))),
                "POST /repos/o/r/issues", "{\"title\":\"t\",\"labels\":[\"bug\"]}",
                "{\"number\":7,\"title\":\"t\",\"state\":\"open\"}");
        assertEquals(7, result.getNumber());
    }

    @Test
    void updates() {
        var result = send(client.issues().update("o", "r", 7, Map.of("title", "t")),
                "PATCH /repos/o/r/issues/7", "{\"title\":\"t\"}",
                "{\"number\":7,\"title\":\"t\",\"state\":\"open\"}");
        assertEquals(7, result.getNumber());
    }

    @Test
    void closes() {
        var result = send(client.issues().close("o", "r", 7),
                "PATCH /repos/o/r/issues/7", "{\"state\":\"closed\",\"state_reason\":\"completed\"}",
                "{\"number\":7,\"title\":\"t\",\"state\":\"open\"}");
        assertEquals(7, result.getNumber());
    }

    @Test
    void reopens() {
        var result = send(client.issues().reopen("o", "r", 7),
                "PATCH /repos/o/r/issues/7", "{\"state\":\"open\"}",
                "{\"number\":7,\"title\":\"t\",\"state\":\"open\"}");
        assertEquals(7, result.getNumber());
    }

    @Test
    void locks() {
        run(client.issues().lock("o", "r", 7, null), "PUT /repos/o/r/issues/7/lock");
    }

    @Test
    void locksWithReason() {
        run(client.issues().lock("o", "r", 7, "spam"), "PUT /repos/o/r/issues/7/lock",
                "{\"lock_reason\":\"spam\"}");
    }

    @Test
    void unlocks() {
        run(client.issues().unlock("o", "r", 7), "DELETE /repos/o/r/issues/7/lock");
    }

    @Test
    void listsComments() {
        var result = list(client.issues().listComments("o", "r", 7), "/repos/o/r/issues/7/comments",
                "[{\"id\":9,\"body\":\"hi\"}]");
        assertEquals("hi", result.get(0).getBody());
    }

    @Test
    void addsComment() {
        var result = send(client.issues().addComment("o", "r", 7, "hi"),
                "POST /repos/o/r/issues/7/comments", "{\"body\":\"hi\"}",
                "{\"id\":9,\"body\":\"hi\"}");
        assertEquals(9L, result.getId());
    }

    @Test
    void updatesComment() {
        var result = send(client.issues().updateComment("o", "r", 9L, "hi"),
                "PATCH /repos/o/r/issues/comments/9", "{\"body\":\"hi\"}",
                "{\"id\":9,\"body\":\"hi\"}");
        assertEquals(9L, result.getId());
    }

    @Test
    void deletesComment() {
        run(client.issues().deleteComment("o", "r", 9L), "DELETE /repos/o/r/issues/comments/9");
    }

    @Test
    void addsLabels() {
        run(client.issues().addLabels("o", "r", 7, List.of("bug")), "POST /repos/o/r/issues/7/labels",
                "{\"labels\":[\"bug\"]}");
    }

    @Test
    void removesLabel() {
        run(client.issues().removeLabel("o", "r", 7, "help wanted"), "DELETE /repos/o/r/issues/7/labels/help%20wanted");
    }

    @Test
    void addsAssignees() {
        var result = send(client.issues().addAssignees("o", "r", 7, List.of("u")),
                "POST /repos/o/r/issues/7/assignees", "{\"assignees\":[\"u\"]}",
                "{\"number\":7,\"title\":\"t\",\"state\":\"open\"}");
        assertEquals(7, result.getNumber());
    }

    @Test
    void removesAssignees() {
        var result = send(client.issues().removeAssignees("o", "r", 7, List.of("u")),
                "DELETE /repos/o/r/issues/7/assignees", "{\"assignees\":[\"u\"]}",
                "{\"number\":7,\"title\":\"t\",\"state\":\"open\"}");
        assertEquals(7, result.getNumber());
    }

    @Test
    void listsLabels() {
        var result = list(client.issues().listLabels("o", "r"), "/repos/o/r/labels",
                "[{\"name\":\"bug\"}]");
        assertEquals("bug", result.get(0).getName());
    }

    @Test
    void createsLabel() {
        var result = send(client.issues().createLabel("o", "r", "bug", "ff0000", null),
                "POST /repos/o/r/labels", "{\"name\":\"bug\",\"color\":\"ff0000\"}",
                "{\"name\":\"bug\"}");
        assertEquals("bug", result.getName());
    }

    @Test
    void deletesLabel() {
        run(client.issues().deleteLabel("o", "r", "bug"), "DELETE /repos/o/r/labels/bug");
    }

    @Test
    void listsMilestones() {
        var result = list(client.issues().listMilestones("o", "r", "all"), "/repos/o/r/milestones?state=all",
                "[{\"title\":\"m\"}]");
        assertEquals("m", result.get(0).getTitle());
    }

    @Test
    void createsMilestone() {
        var result = send(client.issues().createMilestone("o", "r", "m", "d"),
                "POST /repos/o/r/milestones", "{\"title\":\"m\",\"description\":\"d\"}",
                "{\"number\":3}");
        assertEquals(3, result.getNumber());
    }
}
