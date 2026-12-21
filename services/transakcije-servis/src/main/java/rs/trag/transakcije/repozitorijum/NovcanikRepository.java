package rs.trag.transakcije.repozitorijum;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.trag.transakcije.domen.Novcanik;

public interface NovcanikRepository extends JpaRepository<Novcanik, Long> {

    boolean existsByKorisnikIdAndNaziv(Long korisnikId, String naziv);

    boolean existsByKorisnikIdAndNazivAndIdNot(Long korisnikId, String naziv, Long id);

    List<Novcanik> findByKorisnikIdOrderByNazivAsc(Long korisnikId);

    long countByKorisnikId(Long korisnikId);

    @Query("select sum(n.stanje) from Novcanik n where n.korisnikId = :korisnikId")
    BigDecimal ukupnoStanje(@Param("korisnikId") Long korisnikId);
}
