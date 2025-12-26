package com.kmdb.movies_api.repositories;

import com.kmdb.movies_api.entities.Genre;
import com.kmdb.movies_api.entities.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GenreRepository extends JpaRepository<Genre, Long> {

}
