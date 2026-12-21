package rs.trag.transakcije.repozitorijum;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.trag.transakcije.domen.Koverta;

public interface KovertaRepository extends JpaRepository<Koverta, Long> {

    List<Koverta> findByKorisnikIdOrderByIdAsc(Long korisnikId);

    List<Koverta> findByKorisnikIdAndStednjaFalse(Long korisnikId);

    Optional<Koverta> findByKategorija_Id(Long kategorijaId);

    boolean existsByKategorija_Id(Long kategorijaId);

    boolean existsByKorisnikIdAndStednjaTrue(Long korisnikId);

    long countByKorisnikIdAndStednjaTrue(Long korisnikId);

    @Query("select sum(k.stanje) from Koverta k where k.korisnikId = :korisnikId")
    BigDecimal ukupnoStanje(@Param("korisnikId") Long korisnikId);
}
