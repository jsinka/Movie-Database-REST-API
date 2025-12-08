package com.kmdb.movies_api.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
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
    private String name;

    // Creates a column in the entity for 'birthDate' (can't be null)
    @Column(nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    //Actors belongs to Movie set
    @ManyToMany(mappedBy = "actors")
    private Set<Movie> movies = new HashSet<Movie>();

    public Actor(String name, LocalDate birthDate) {
        this.name = name;
        this.birthDate = birthDate;
    }

    public Actor() {

    }

    public Long getId() {
        return id;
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
}