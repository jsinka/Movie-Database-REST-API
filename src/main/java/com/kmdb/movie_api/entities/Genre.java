package com.kmdb.movies_api.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.kmdb.movies_api.validation.OnCreate;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class Genre {

    // Next variable is defined as primary key
    @Id
    // Determines how primary key is generated. "Identity" says, that database generates it automatically.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Creates a column in the entity for 'name' (can't be null)
    @Column(nullable = false)
    @NotBlank(groups = {OnCreate.class})
    private String name;

    // Genres belong to Movie set
    @ManyToMany(mappedBy = "genres")
    @JsonIgnoreProperties("genres")
    Set<Movie> movies = new HashSet<Movie>();

    public Set<Movie> getMovies() {
        return movies;
    }

    public void setMovies(Set<Movie> movies) {
        this.movies = movies;
    }

    public Genre(String name) {
        this.name = name;
    }

    public Genre() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void addMovie(Movie movie) {
        this.movies.add(movie);
        if (!movie.getGenres().contains(this)) {
            movie.getGenres().add(this);
        }
    }

    @Override
    public boolean equals(Object o) {

        // Check, if it's the exact same memory address
        if (this == o) return true;

        // Check, if the other object is null or a different class
        if (o == null || getClass() != o.getClass()) return false;

        Genre genre = (Genre) o;

        // If the ID is null, it's a new entity and only equals itself
        return Objects.equals(id, genre.id) && id != null;
    }

    @Override
    public int hashCode() {
        // We use a constant prime number if the ID is null to maintain the contract
        // that hashCode shouldn't change after the object is created.
        return Objects.hash(id);
    }
}
