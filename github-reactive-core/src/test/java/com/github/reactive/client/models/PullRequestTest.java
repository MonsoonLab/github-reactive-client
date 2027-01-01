package com.github.reactive.client.models;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PullRequestTest {

    @Test
    void testGettersAndSetters() {
        PullRequest pr = new PullRequest();
        
        pr.setId(123L);
        assertEquals(123L, pr.getId());
        
        pr.setNumber(1);
        assertEquals(1, pr.getNumber());
        
        pr.setTitle("Test PR");
        assertEquals("Test PR", pr.getTitle());
        
        pr.setBody("PR body");
        assertEquals("PR body", pr.getBody());
        
        pr.setState("open");
        assertEquals("open", pr.getState());
        
        pr.setLocked(false);
        assertFalse(pr.getLocked());
        
        pr.setDraft(false);
        assertFalse(pr.getDraft());
        
        pr.setMerged(false);
        assertFalse(pr.getMerged());
        
        pr.setMergeable(true);
        assertTrue(pr.getMergeable());
        
        pr.setRebaseable(true);
        assertTrue(pr.getRebaseable());
        
        User user = new User();
        pr.setUser(user);
        assertEquals(user, pr.getUser());
        
        pr.setAssignee(user);
        assertEquals(user, pr.getAssignee());
        
        pr.setMergedBy(user);
        assertEquals(user, pr.getMergedBy());
        
        pr.setMergeCommitSha("abc123");
        assertEquals("abc123", pr.getMergeCommitSha());
        
        PullRequest.Branch head = new PullRequest.Branch();
        head.setRef("feature-branch");
        pr.setHead(head);
        assertEquals("feature-branch", pr.getHead().getRef());
        
        PullRequest.Branch base = new PullRequest.Branch();
        base.setRef("main");
        pr.setBase(base);
        assertEquals("main", pr.getBase().getRef());
        
        pr.setAdditions(100);
        assertEquals(100, pr.getAdditions());
        
        pr.setDeletions(50);
        assertEquals(50, pr.getDeletions());
        
        pr.setChangedFiles(10);
        assertEquals(10, pr.getChangedFiles());
        
        pr.setComments(5);
        assertEquals(5, pr.getComments());
        
        pr.setReviewComments(3);
        assertEquals(3, pr.getReviewComments());
        
        pr.setCommits(10);
        assertEquals(10, pr.getCommits());
        
        Instant now = Instant.now();
        pr.setCreatedAt(now);
        assertEquals(now, pr.getCreatedAt());
        
        pr.setUpdatedAt(now);
        assertEquals(now, pr.getUpdatedAt());
        
        pr.setClosedAt(now);
        assertEquals(now, pr.getClosedAt());
        
        pr.setMergedAt(now);
        assertEquals(now, pr.getMergedAt());
        
        pr.setUrl("https://api.github.com/repos/owner/repo/pulls/1");
        assertEquals("https://api.github.com/repos/owner/repo/pulls/1", pr.getUrl());
        
        pr.setHtmlUrl("https://github.com/owner/repo/pull/1");
        assertEquals("https://github.com/owner/repo/pull/1", pr.getHtmlUrl());
    }
}

