package ma.enset.creditservice;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
public class Demande {
    public enum Statut { EN_ATTENTE, ACCEPTEE, REFUSEE }
    public enum Canal { ANGULAR, TELEGRAM }

    @Id
    private String reference;
    private Long customerId;
    private BigDecimal montant;
    private int duree; // en mois
    @Enumerated(EnumType.STRING)
    private Canal canal;
    @Enumerated(EnumType.STRING)
    private Statut statut;
    private String motif;
    private Instant dateDepot;
    private Instant dateDecision;
    @Version
    private Long version;

    protected Demande() {
    }

    Demande(Long customerId, BigDecimal montant, int duree, Canal canal) {
        this.reference = "CR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.customerId = customerId;
        this.montant = montant;
        this.duree = duree;
        this.canal = canal;
        this.statut = Statut.EN_ATTENTE;
        this.dateDepot = Instant.now();
    }

    void decider(boolean accepte, String motif) {
        this.statut = accepte ? Statut.ACCEPTEE : Statut.REFUSEE;
        this.motif = motif;
        this.dateDecision = Instant.now();
    }

    public String getReference() { return reference; }
    public Long getCustomerId() { return customerId; }
    public BigDecimal getMontant() { return montant; }
    public int getDuree() { return duree; }
    public Canal getCanal() { return canal; }
    public Statut getStatut() { return statut; }
    public String getMotif() { return motif; }
    public Instant getDateDepot() { return dateDepot; }
    public Instant getDateDecision() { return dateDecision; }
}
