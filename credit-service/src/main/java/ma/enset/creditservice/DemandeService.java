package ma.enset.creditservice;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
@Transactional
public class DemandeService {
    private final DemandeRepository repository;

    private final EvenementRepository evenements;
    private final JsonMapper json;

    public DemandeService(DemandeRepository repository, EvenementRepository evenements, JsonMapper json) {
        this.repository = repository;
        this.evenements = evenements;
        this.json = json;
    }

    public Demande deposer(Long customerId, BigDecimal montant, int duree, Demande.Canal canal) {
        if (montant == null || montant.compareTo(BigDecimal.valueOf(1_000)) < 0
                || montant.compareTo(BigDecimal.valueOf(500_000)) > 0)
            throw erreur(HttpStatus.BAD_REQUEST, "Le montant doit être entre 1000 et 500000 MAD");
        if (duree < 6 || duree > 84)
            throw erreur(HttpStatus.BAD_REQUEST, "La durée doit être entre 6 et 84 mois");
        Demande demande = repository.save(new Demande(customerId, montant, duree, canal));
        enregistrerEvenement("DEMANDE_CREEE", demande);
        return demande;
    }

    public Demande decider(String reference, boolean accepte, String motif) {
        if (motif == null || motif.isBlank())
            throw erreur(HttpStatus.BAD_REQUEST, "Le motif est obligatoire");
        Demande demande = trouver(reference);
        if (demande.getStatut() != Demande.Statut.EN_ATTENTE)
            throw erreur(HttpStatus.CONFLICT, "Demande déjà traitée");
        demande.decider(accepte, motif);
        repository.saveAndFlush(demande);
        enregistrerEvenement("DECISION_PRISE", demande);
        return demande;
    }

    public Demande trouver(String reference) {
        return repository.findById(reference)
                .orElseThrow(() -> erreur(HttpStatus.NOT_FOUND, "Demande introuvable"));
    }

    public List<Demande> duClient(Long customerId) {
        return repository.findByCustomerIdOrderByDateDepotDesc(customerId);
    }

    public List<Demande> toutes() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "dateDepot"));
    }

    private void enregistrerEvenement(String type, Demande demande) {
        String id = UUID.randomUUID().toString();
        Map<String, Object> contenu = Map.of("eventId", id, "type", type, "reference", demande.getReference(),
                "customerId", demande.getCustomerId(), "statut", demande.getStatut(),
                "motif", Objects.toString(demande.getMotif(), ""));
        evenements.save(new Evenement(id, demande.getReference(), json.writeValueAsString(contenu)));
    }

    public record Stats(long enAttente, long acceptees, long refusees, Double delaiMoyenHeures) {}

    // Période de dépôt : bornes incluses, facultatives
    public Stats statistiques(LocalDate du, LocalDate au) {
        ZoneId zone = ZoneId.systemDefault();
        List<Demande> periode = repository.findAll().stream()
                .filter(d -> du == null || !d.getDateDepot().isBefore(du.atStartOfDay(zone).toInstant()))
                .filter(d -> au == null || d.getDateDepot().isBefore(au.plusDays(1).atStartOfDay(zone).toInstant()))
                .toList();
        OptionalDouble delai = periode.stream().filter(d -> d.getDateDecision() != null)
                .mapToLong(d -> Duration.between(d.getDateDepot(), d.getDateDecision()).toSeconds())
                .average();
        return new Stats(compter(periode, Demande.Statut.EN_ATTENTE), compter(periode, Demande.Statut.ACCEPTEE),
                compter(periode, Demande.Statut.REFUSEE), delai.isPresent() ? delai.getAsDouble() / 3600 : null);
    }

    private static long compter(List<Demande> demandes, Demande.Statut statut) {
        return demandes.stream().filter(d -> d.getStatut() == statut).count();
    }

    private static ResponseStatusException erreur(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
