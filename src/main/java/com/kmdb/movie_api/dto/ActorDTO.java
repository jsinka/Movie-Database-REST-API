package com.kmdb.movie_api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public record ActorDTO(
        Long id,
        String name,
        @JsonFormat(shape= JsonFormat.Shape.STRING, pattern="yyyy-MM-dd")
        LocalDate birthDate
) {}
