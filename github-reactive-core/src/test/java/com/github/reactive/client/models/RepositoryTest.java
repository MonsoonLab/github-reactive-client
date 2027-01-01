package com.github.reactive.client.models;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {

    @Test
    void testGettersAndSetters() {
        Repository repo = new Repository();
        
        repo.setId(123L);
        assertEquals(123L, repo.getId());
        
        repo.setName("test-repo");
        assertEquals("test-repo", repo.getName());
        
        repo.setFullName("owner/test-repo");
        assertEquals("owner/test-repo", repo.getFullName());
        
        repo.setDescription("Test description");
        assertEquals("Test description", repo.getDescription());
        
        repo.setIsPrivate(false);
        assertFalse(repo.getIsPrivate());
        
        repo.setIsFork(true);
        assertTrue(repo.getIsFork());
        
        repo.setUrl("https://api.github.com/repos/owner/test-repo");
        assertEquals("https://api.github.com/repos/owner/test-repo", repo.getUrl());
        
        repo.setHtmlUrl("https://github.com/owner/test-repo");
        assertEquals("https://github.com/owner/test-repo", repo.getHtmlUrl());
        
        repo.setCloneUrl("https://github.com/owner/test-repo.git");
        assertEquals("https://github.com/owner/test-repo.git", repo.getCloneUrl());
        
        repo.setDefaultBranch("main");
        assertEquals("main", repo.getDefaultBranch());
        
        repo.setLanguage("Java");
        assertEquals("Java", repo.getLanguage());
        
        repo.setStargazersCount(100);
        assertEquals(100, repo.getStargazersCount());
        
        repo.setWatchersCount(50);
        assertEquals(50, repo.getWatchersCount());
        
        repo.setForksCount(25);
        assertEquals(25, repo.getForksCount());
        
        repo.setOpenIssuesCount(10);
        assertEquals(10, repo.getOpenIssuesCount());
        
        User owner = new User();
        repo.setOwner(owner);
        assertEquals(owner, repo.getOwner());
        
        Instant now = Instant.now();
        repo.setCreatedAt(now);
        assertEquals(now, repo.getCreatedAt());
        
        repo.setUpdatedAt(now);
        assertEquals(now, repo.getUpdatedAt());
        
        repo.setPushedAt(now);
        assertEquals(now, repo.getPushedAt());
    }
}

