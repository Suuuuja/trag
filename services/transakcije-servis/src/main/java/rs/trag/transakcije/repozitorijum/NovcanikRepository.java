package rs.trag.transakcije.repozitorijum;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import rs.trag.transakcije.domen.Novcanik;

public interface NovcanikRepository extends JpaRepository<Novcanik, Long> {

    boolean existsByKorisnikIdAndNaziv(Long korisnikId, String naziv);

    boolean existsByKorisnikIdAndNazivAndIdNot(Long korisnikId, String naziv, Long id);

    List<Novcanik> findByKorisnikIdOrderByNazivAsc(Long korisnikId);

    long countByKorisnikId(Long korisnikId);
}