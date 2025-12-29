package com.kmdb.movie_api.dto;

public record MovieDTO(
        Long id,
        String title,
        Integer releaseYear
) {}
