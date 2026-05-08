package com.netflix.queryregistry.repository;

import com.netflix.queryregistry.model.Content;

import java.util.List;

public interface ContentRepository {
    List<Content> findById(Long id);
    List<Content> findByGenre(String genre);
    List<Content> topByWatchCount(int limit);
    List<Content> newReleases(int limit);
    List<Content> watchedByUser(Long userId, int limit);
}
