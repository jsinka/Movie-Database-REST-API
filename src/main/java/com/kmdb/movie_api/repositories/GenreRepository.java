package com.kmdb.movie_api.repositories;

import com.kmdb.movie_api.dto.GenreDTO;
import com.kmdb.movie_api.entities.Genre;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Long> {

    @Query("SELECT new com.kmdb.movie_api.dto.GenreDTO(g.id, g.name) FROM Genre g")
    Page<GenreDTO> findAllProjected(Pageable pageable);

    @Query("SELECT new com.kmdb.movie_api.dto.GenreDTO(g.id, g.name) FROM Genre g WHERE g.id = :genreId")
    Optional<GenreDTO> findByIdProjected(Long genreId);

}
