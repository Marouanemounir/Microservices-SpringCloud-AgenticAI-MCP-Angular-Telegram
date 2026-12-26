package ma.enset.creditservice;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class DemandeService {
    private final DemandeRepository repository;

    public DemandeService(DemandeRepository repository) {
        this.repository = repository;
    }

    public Demande deposer(Long customerId, BigDecimal montant, int duree, Demande.Canal canal) {
        if (montant == null || montant.compareTo(BigDecimal.valueOf(1_000)) < 0
                || montant.compareTo(BigDecimal.valueOf(500_000)) > 0)
            throw erreur(HttpStatus.BAD_REQUEST, "Le montant doit être entre 1000 et 500000 MAD");
        if (duree < 6 || duree > 84)
            throw erreur(HttpStatus.BAD_REQUEST, "La durée doit être entre 6 et 84 mois");
        return repository.save(new Demande(customerId, montant, duree, canal));
    }

    public Demande decider(String reference, boolean accepte, String motif) {
        if (motif == null || motif.isBlank())
            throw erreur(HttpStatus.BAD_REQUEST, "Le motif est obligatoire");
        Demande demande = trouver(reference);
        if (demande.getStatut() != Demande.Statut.EN_ATTENTE)
            throw erreur(HttpStatus.CONFLICT, "Demande déjà traitée");
        demande.decider(accepte, motif);
        return repository.saveAndFlush(demande);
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

    private static ResponseStatusException erreur(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
