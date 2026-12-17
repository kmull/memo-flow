package pl.memoflow.deck;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pl.memoflow.auth.User;

import java.time.Instant;

@Entity
@Table(name = "decks")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Deck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id")
    private User owner;

    private String name;
    private String description;
    private Instant createdAt;

    public Deck(User owner, String name, String description, Instant createdAt) {
        this.owner = owner;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
    }

    public void rename(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
