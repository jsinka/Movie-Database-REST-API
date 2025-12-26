package com.kmdb.movies_api.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.kmdb.movies_api.util.LocalDateConverter;
import com.kmdb.movies_api.validation.OnCreate;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.type.descriptor.java.LocalDateJavaType;
import org.springframework.data.jpa.convert.threeten.Jsr310JpaConverters;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class Actor {
    // Next variable is defined as primary key
    @Id
    // Determines how primary key is generated. "Identity" says, that database generates it automatically.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Creates a column in the entity for 'name' (can't be null)
    @Column(nullable = false)
    @NotBlank(groups = {OnCreate.class})
    private String name;

    // Creates a column in the entity for 'birthDate' (can't be null)
    @Column(nullable = false)
    @Convert(converter = LocalDateConverter.class)
    @NotNull(message="Birthdate is required.", groups = {OnCreate.class})
    @Past(message="Birthdate must be in the past.")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    //Actors belongs to Movie set
    @ManyToMany(mappedBy = "actors")
    @JsonIgnoreProperties("actors")
    Set<Movie> movies = new HashSet<Movie>();

    public Set<Movie> getMovies() {
        return movies;
    }

    public void setMovies(Set<Movie> movies) {
        this.movies = movies;
    }

    public Actor(String name, LocalDate birthDate) {
        this.name = name;
        this.birthDate = birthDate;
    }

    public Actor() {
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

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public void addMovie(Movie movie) {
        if (!this.movies.contains(movie)) {
            this.movies.add(movie);
        }
//        if (!movie.getActors().contains(this)) {
//            movie.getActors().add(this);
//        }
        if (movie.getActors() != null && !movie.getActors().contains(this)) {
            movie.getActors().add(this);
        }
    }

    @Override
    public boolean equals(Object o) {

        // Check, if it's the exact same memory address
        if (this == o) return true;

        // Check, if the other object is null or a different class
        if (o == null || getClass() != o.getClass()) return false;

        Actor actor = (Actor) o;

        // If the ID is null, it's a new entity and only equals itself
        return Objects.equals(id, actor.id) && id != null;
    }

    @Override
    public int hashCode() {
        // We use a constant prime number if the ID is null to maintain the contract
        // that hashCode shouldn't change after the object is created.
        return Objects.hash(id);
    }
}