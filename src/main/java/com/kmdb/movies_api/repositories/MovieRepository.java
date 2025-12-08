package com.kmdb.movies_api.repositories;

import com.kmdb.movies_api.entities.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    /**
     * Finds all Movies that belong to a Genre with the given ID.
     * The syntax 'Genres_Id' tells Spring to look inside the 'genres'
     * collection on the Movie entity and match the 'id' of the Genre object.
     */
    List<Movie> findByGenres_Id(Long genreId);

    List<Movie> findByReleaseYear(Integer releaseYear);

    List<Movie> findByActors_Id(Long id);
}
