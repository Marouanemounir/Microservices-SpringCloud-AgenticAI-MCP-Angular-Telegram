package ma.enset.creditservice;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvenementRepository extends JpaRepository<Evenement, String> {
    List<Evenement> findByPublieFalseOrderByDate();
}
