package rs.trag.transakcije.repozitorijum;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import rs.trag.transakcije.domen.Upozorenje;

public interface UpozorenjeRepository extends JpaRepository<Upozorenje, Long> {

    List<Upozorenje> findByKorisnikIdOrderByVremeDescIdDesc(Long korisnikId);
}
