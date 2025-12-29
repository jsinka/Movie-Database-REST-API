package com.kmdb.movie_api.repositories;

import com.kmdb.movie_api.dto.ActorDTO;
import com.kmdb.movie_api.entities.Actor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ActorRepository extends JpaRepository<Actor, Long> {

    // Fetch slim DTOs for general list
    @Query("SELECT new com.kmdb.movie_api.dto.ActorDTO(a.id, a.name, a.birthDate) FROM Actor a")
    Page<ActorDTO> findAllProjected(Pageable pageable);

    // Fetch slim DTOs for the search results
    @Query("SELECT new com.kmdb.movie_api.dto.ActorDTO(a.id, a.name, a.birthDate) FROM Actor a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<ActorDTO> findByNameContainingIgnoreCaseProjected(String name, Pageable pageable);

    // Fetch slim DTOs for search by ID
    @Query("SELECT new com.kmdb.movie_api.dto.ActorDTO(a.id, a.name, a.birthDate) FROM Actor a WHERE a.id = :actorId")
    Optional<ActorDTO> findByIdProjected(Long actorId);

    public Page<Actor> findByNameContainingIgnoreCase(String name, Pageable pageable);
    public Page<Actor> findByMovies_Id(Long movieId, Pageable pageable);
    long countByNameContainingIgnoreCase(String name);
    long countById(Long actorId);
    long countByMovies_Id(Long movieId);
}