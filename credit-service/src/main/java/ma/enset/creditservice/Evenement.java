package ma.enset.creditservice;

import jakarta.persistence.*;

import java.time.Instant;

// Outbox : écrit dans la même transaction que la demande, publié ensuite
@Entity
public class Evenement {
    @Id
    private String id;
    private String reference;
    @Column(length = 2000)
    private String contenu;
    private Instant date;
    private boolean publie;

    protected Evenement() {
    }

    Evenement(String id, String reference, String contenu) {
        this.id = id;
        this.reference = reference;
        this.contenu = contenu;
        this.date = Instant.now();
    }

    void marquerPublie() { this.publie = true; }
    public String getReference() { return reference; }
    public String getContenu() { return contenu; }
}
