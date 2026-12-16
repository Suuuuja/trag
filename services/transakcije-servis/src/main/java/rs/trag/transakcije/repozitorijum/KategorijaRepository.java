package rs.trag.transakcije.repozitorijum;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import rs.trag.transakcije.domen.Kategorija;

public interface KategorijaRepository extends JpaRepository<Kategorija, Long> {

    boolean existsByKorisnikId(Long korisnikId);

    long countByKorisnikId(Long korisnikId);

    List<Kategorija> findByKorisnikIdOrderByNazivAsc(Long korisnikId);

    boolean existsByKorisnikIdAndNadkategorijaIsNullAndNaziv(Long korisnikId, String naziv);

    boolean existsByNadkategorija_IdAndNaziv(Long nadkategorijaId, String naziv);
}