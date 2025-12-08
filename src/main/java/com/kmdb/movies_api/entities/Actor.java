package entities;


import org.springframework.data.annotation.Id;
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
    private LocalDate birthDate;

    //Actors belongs to Movie set
    @ManyToMany(mappedBy = "actors")
    private Set<Movie> movies = new HashSet<Movie>();

    public Actor(String name, LocalDate birthDate) {
        this.name = name;
        this.birthDate = birthDate;
    }
}