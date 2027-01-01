package com.github.reactive.client.models;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IssueTest {

    @Test
    void testGettersAndSetters() {
        Issue issue = new Issue();
        
        issue.setId(789L);
        assertEquals(789L, issue.getId());
        
        issue.setNumber(1);
        assertEquals(1, issue.getNumber());
        
        issue.setTitle("Test Issue");
        assertEquals("Test Issue", issue.getTitle());
        
        issue.setBody("Issue body");
        assertEquals("Issue body", issue.getBody());
        
        issue.setState("open");
        assertEquals("open", issue.getState());
        
        issue.setLocked(false);
        assertFalse(issue.getLocked());
        
        User user = new User();
        issue.setUser(user);
        assertEquals(user, issue.getUser());
        
        issue.setAssignee(user);
        assertEquals(user, issue.getAssignee());
        
        List<User> assignees = Arrays.asList(user);
        issue.setAssignees(assignees);
        assertEquals(assignees, issue.getAssignees());
        
        Issue.Label label = new Issue.Label();
        label.setName("bug");
        List<Issue.Label> labels = Arrays.asList(label);
        issue.setLabels(labels);
        assertEquals(labels, issue.getLabels());
        
        Issue.Milestone milestone = new Issue.Milestone();
        issue.setMilestone(milestone);
        assertEquals(milestone, issue.getMilestone());
        
        issue.setComments(5);
        assertEquals(5, issue.getComments());
        
        Issue.PullRequest pr = new Issue.PullRequest();
        issue.setPullRequest(pr);
        assertEquals(pr, issue.getPullRequest());
        
        Instant now = Instant.now();
        issue.setCreatedAt(now);
        assertEquals(now, issue.getCreatedAt());
        
        issue.setUpdatedAt(now);
        assertEquals(now, issue.getUpdatedAt());
        
        issue.setClosedAt(now);
        assertEquals(now, issue.getClosedAt());
        
        issue.setUrl("https://api.github.com/repos/owner/repo/issues/1");
        assertEquals("https://api.github.com/repos/owner/repo/issues/1", issue.getUrl());
        
        issue.setHtmlUrl("https://github.com/owner/repo/issues/1");
        assertEquals("https://github.com/owner/repo/issues/1", issue.getHtmlUrl());
    }

    @Test
    void testLabel() {
        Issue.Label label = new Issue.Label();
        label.setId(1L);
        label.setName("bug");
        label.setColor("d73a4a");
        label.setDescription("Something isn't working");
        
        assertEquals(1L, label.getId());
        assertEquals("bug", label.getName());
        assertEquals("d73a4a", label.getColor());
        assertEquals("Something isn't working", label.getDescription());
    }

    @Test
    void testMilestone() {
        Issue.Milestone milestone = new Issue.Milestone();
        milestone.setId(1L);
        milestone.setNumber(1);
        milestone.setTitle("v1.0");
        milestone.setDescription("First release");
        milestone.setState("open");
        
        assertEquals(1L, milestone.getId());
        assertEquals(1, milestone.getNumber());
        assertEquals("v1.0", milestone.getTitle());
        assertEquals("First release", milestone.getDescription());
        assertEquals("open", milestone.getState());
    }

    @Test
    void testPullRequest() {
        Issue.PullRequest pr = new Issue.PullRequest();
        pr.setUrl("https://api.github.com/repos/owner/repo/pulls/1");
        pr.setHtmlUrl("https://github.com/owner/repo/pull/1");
        
        assertEquals("https://api.github.com/repos/owner/repo/pulls/1", pr.getUrl());
        assertEquals("https://github.com/owner/repo/pull/1", pr.getHtmlUrl());
    }
}

