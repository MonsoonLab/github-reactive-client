package com.github.reactive.client.models;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommitTest {

    @Test
    void testGettersAndSetters() {
        Commit commit = new Commit();
        
        commit.setSha("abc123");
        assertEquals("abc123", commit.getSha());
        
        commit.setUrl("https://api.github.com/repos/owner/repo/commits/abc123");
        assertEquals("https://api.github.com/repos/owner/repo/commits/abc123", commit.getUrl());
        
        User author = new User();
        commit.setAuthor(author);
        assertEquals(author, commit.getAuthor());
        
        User committer = new User();
        commit.setCommitter(committer);
        assertEquals(committer, commit.getCommitter());
        
        Commit.CommitDetails details = new Commit.CommitDetails();
        commit.setCommit(details);
        assertEquals(details, commit.getCommit());
        
        Commit parent = new Commit();
        List<Commit> parents = Arrays.asList(parent);
        commit.setParents(parents);
        assertEquals(parents, commit.getParents());
        
    }

    @Test
    void testCommitDetails() {
        Commit.CommitDetails details = new Commit.CommitDetails();
        
        details.setMessage("Commit message");
        assertEquals("Commit message", details.getMessage());
        
        Commit.GitActor author = new Commit.GitActor();
        details.setAuthor(author);
        assertEquals(author, details.getAuthor());
        
        Commit.GitActor committer = new Commit.GitActor();
        details.setCommitter(committer);
        assertEquals(committer, details.getCommitter());
        
        Instant now = Instant.now();
        author.setDate(now);
        assertEquals(now, details.getAuthor().getDate());

        details.setCommentCount(5);
        assertEquals(5, details.getCommentCount());
    }
}

