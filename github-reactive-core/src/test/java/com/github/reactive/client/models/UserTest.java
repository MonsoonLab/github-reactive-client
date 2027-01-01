package com.github.reactive.client.models;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void testGettersAndSetters() {
        User user = new User();
        
        user.setId(456L);
        assertEquals(456L, user.getId());
        
        user.setLogin("testuser");
        assertEquals("testuser", user.getLogin());
        
        user.setName("Test User");
        assertEquals("Test User", user.getName());
        
        user.setEmail("test@example.com");
        assertEquals("test@example.com", user.getEmail());
        
        user.setBio("Test bio");
        assertEquals("Test bio", user.getBio());
        
        user.setCompany("Test Company");
        assertEquals("Test Company", user.getCompany());
        
        user.setBlog("https://test.com");
        assertEquals("https://test.com", user.getBlog());
        
        user.setLocation("Test Location");
        assertEquals("Test Location", user.getLocation());
        
        user.setAvatarUrl("https://avatar.url");
        assertEquals("https://avatar.url", user.getAvatarUrl());
        
        user.setHtmlUrl("https://github.com/testuser");
        assertEquals("https://github.com/testuser", user.getHtmlUrl());
        
        user.setType("User");
        assertEquals("User", user.getType());
        
        user.setSiteAdmin(false);
        assertFalse(user.getSiteAdmin());
        
        user.setPublicRepos(10);
        assertEquals(10, user.getPublicRepos());
        
        user.setPublicGists(5);
        assertEquals(5, user.getPublicGists());
        
        user.setFollowers(100);
        assertEquals(100, user.getFollowers());
        
        user.setFollowing(50);
        assertEquals(50, user.getFollowing());
        
        Instant now = Instant.now();
        user.setCreatedAt(now);
        assertEquals(now, user.getCreatedAt());
        
        user.setUpdatedAt(now);
        assertEquals(now, user.getUpdatedAt());
    }
}

