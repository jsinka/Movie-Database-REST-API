package com.kmdb.movies_api.repositories;

import com.kmdb.movies_api.entities.Actor;
import com.kmdb.movies_api.entities.Movie;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActorRepository extends JpaRepository<Actor, Long> {
    public Page<Actor> findByNameContainingIgnoreCase(String name, Pageable pageable);
    public Page<Actor> findByMovies_Id(Long movieId, Pageable pageable);
    long countByNameContainingIgnoreCase(String name);
    long countById(Long actorId);
    long countByMovies_Id(Long movieId);
}