package ma.enset.creditservice;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/demandes")
public class DemandeController {
    record Depot(BigDecimal montant, int duree) {}
    record Decision(boolean accepte, String motif) {}

    private final DemandeService service;

    public DemandeController(DemandeService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public Demande deposer(@RequestBody Depot depot, JwtAuthenticationToken auth) {
        return service.deposer(customerId(auth), depot.montant(), depot.duree(), Demande.Canal.ANGULAR);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENT','CONSEILLER')")
    public List<Demande> liste(JwtAuthenticationToken auth) {
        return conseiller(auth) ? service.toutes() : service.duClient(customerId(auth));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('CONSEILLER')")
    public DemandeService.Stats stats(@RequestParam(required = false) java.time.LocalDate du,
                                      @RequestParam(required = false) java.time.LocalDate au) {
        return service.statistiques(du, au);
    }

    @GetMapping("/{reference}")
    @PreAuthorize("hasAnyRole('CLIENT','CONSEILLER')")
    public Demande consulter(@PathVariable String reference, JwtAuthenticationToken auth) {
        Demande demande = service.trouver(reference);
        if (!conseiller(auth) && !demande.getCustomerId().equals(customerId(auth)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès interdit");
        return demande;
    }

    @PutMapping("/{reference}/decision")
    @PreAuthorize("hasRole('CONSEILLER')")
    public Demande decider(@PathVariable String reference, @RequestBody Decision decision) {
        return service.decider(reference, decision.accepte(), decision.motif());
    }

    private static boolean conseiller(JwtAuthenticationToken auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CONSEILLER"));
    }

    // L'identité vient uniquement du jeton
    static Long customerId(JwtAuthenticationToken auth) {
        Number id = auth.getToken().getClaim("customer_id");
        if (id == null) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Compte sans client associé");
        return id.longValue();
    }
}
