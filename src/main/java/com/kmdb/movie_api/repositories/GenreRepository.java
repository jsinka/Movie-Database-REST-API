package com.kmdb.movie_api.repositories;

import com.kmdb.movie_api.entities.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GenreRepository extends JpaRepository<Genre, Long> {

}
