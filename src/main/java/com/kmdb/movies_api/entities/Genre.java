package com.kmdb.movies_api.entities;

import jakarta.persistence.*;

import java.util.HashSet;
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
    private String name;

    // Genres belong to Movie set
    @ManyToMany(mappedBy = "genres")
    Set<Movie> movies = new HashSet<Movie>();

    public Genre(String name) {
        this.name = name;
    }

    public Genre() {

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
}
