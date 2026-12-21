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


    boolean existsByKorisnikIdAndNadkategorijaIsNullAndNazivAndIdNot(Long korisnikId, String naziv, Long id);

    boolean existsByNadkategorija_IdAndNazivAndIdNot(Long nadkategorijaId, String naziv, Long id);


    boolean existsByNadkategorija_Id(Long nadkategorijaId);
}