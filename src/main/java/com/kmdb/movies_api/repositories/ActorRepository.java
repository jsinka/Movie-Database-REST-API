package com.kmdb.movies_api.repositories;

import com.kmdb.movies_api.entities.Actor;
import com.kmdb.movies_api.entities.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActorRepository extends JpaRepository<Actor, Long> {
    public List<Actor> findByName(String name);
    public List<Actor> findByMovies_Id(Long movieId);
}