package com.kmdb.movies_api.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.kmdb.movies_api.validation.OnCreate;
import com.kmdb.movies_api.validation.OnUpdate;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class Movie {
    // Next variable is defined as primary key
    @Id
    // Determines how primary key is generated. "Identity" says, that database generates it automatically.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Creates a column in the entity for 'name' (can't be null)
    @Column(nullable = false)
    @NotBlank(groups = {OnCreate.class})
    private String title;

    // Creates a column in the entity for 'releaseYear' (can't be null)
    @Column(nullable = false)
    @NotNull(groups = {OnCreate.class})
    @Min(value=1, message="Movie's release year must be a positive number")
    @Max(value=2025, message = "Movie's release year must not be in the future")
    private Integer releaseYear;

    // Creates a column in the entity for 'duration' (can't be null)
    @Column(nullable = false)
    @NotNull(groups = {OnCreate.class})
    @Min(value=1, message="Movie's duration must be a positive number")
    private Integer duration;

    // Initialize Movie table, associate with actors
    @ManyToMany
    @JoinTable(
            name = "movie_actors",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "actor_id")

    )
    @JsonIgnoreProperties("movies")
    Set<Actor> actors = new HashSet<Actor>();

    public Set<Actor> getActors() {
        return actors;
    }

    public void setActors(Set<Actor> actors) {
        this.actors = actors;
    }

    // Initialize Movie table, associate with genres
    @ManyToMany
    @JoinTable(
            name = "movie_genres",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    @JsonIgnoreProperties("movies")
    Set<Genre> genres = new HashSet<>();

    public Set<Genre> getGenres() {
        return genres;
    }

    public void setGenres(Set<Genre> genres) {
        this.genres = genres;
    }

    public Movie(String title, Integer releaseYear, Integer duration) {
        this.title = title;
        this.releaseYear = releaseYear;
        this.duration = duration;
    }

    public Movie() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public void addGenre(Genre genre) {
        // 1. Check if actor is already linked to this movie
        // This calls the Actor.equals() method we just wrote!
        if (!this.genres.contains(genre)) {
            this.genres.add(genre);
        }
        // CRITICAL: Update the inverse side (Genre's movies set)
        if (genre.getMovies()!= null && !genre.getMovies().contains(this)) {
            genre.getMovies().add(this);
        }
    }

    public void addActor(Actor actor) {
        // 1. Check if actor is already linked to this movie
        // This calls the Actor.equals() method we just wrote!
        if (!this.actors.contains(actor)) {
            this.actors.add(actor);
        }
        // CRITICAL: Update the inverse side (Actor's movies set)
        if (actor.getMovies()!= null && !actor.getMovies().contains(this)) {
            actor.getMovies().add(this);
        }
    }

    @Override
    public boolean equals(Object o) {

        // Check, if it's the exact same memory address
        if (this == o) return true;

        // Check, if the other object is null or a different class
        if (o == null || getClass() != o.getClass()) return false;

        Movie movie = (Movie) o;

        // If the ID is null, it's a new entity and only equals itself
        return Objects.equals(id, movie.id) && id != null;
    }

    @Override
    public int hashCode() {
        // We use a constant prime number if the ID is null to maintain the contract
        // that hashCode shouldn't change after the object is created.
        return Objects.hash(id);
    }
}
