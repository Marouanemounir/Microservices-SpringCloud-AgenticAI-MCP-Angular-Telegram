package ma.enset.creditservice;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DemandeRepository extends JpaRepository<Demande, String> {
    List<Demande> findByCustomerIdOrderByDateDepotDesc(Long customerId);
}
