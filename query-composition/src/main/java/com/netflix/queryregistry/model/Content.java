package com.netflix.queryregistry.model;

import java.time.LocalDateTime;

public record Content(
    Long id,
    String title,
    String genre,
    LocalDateTime releaseDate,
    Long watchCount
) {}
