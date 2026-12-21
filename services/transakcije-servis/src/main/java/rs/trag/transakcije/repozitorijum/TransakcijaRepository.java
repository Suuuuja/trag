package rs.trag.transakcije.repozitorijum;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.trag.transakcije.domen.Transakcija;
import rs.trag.transakcije.domen.VrstaTransakcije;

public interface TransakcijaRepository extends JpaRepository<Transakcija, Long> {

    boolean existsByNovcanik_Id(Long novcanikId);

    // Za brisanje kategorije: da li na nju ima upisanih transakcija
    boolean existsByKategorija_Id(Long kategorijaId);

    @Query("""
            select new rs.trag.transakcije.repozitorijum.ZbirKategorije(t.kategorija.id, sum(t.iznos))
            from Transakcija t
            where t.korisnikId = :korisnikId
              and t.vrsta = :vrsta
              and t.datum between :od and :doDatuma
            group by t.kategorija.id
            """)
    List<ZbirKategorije> zbiroviPoKategorijama(@Param("korisnikId") Long korisnikId,
                                               @Param("vrsta") VrstaTransakcije vrsta,
                                               @Param("od") LocalDate od,
                                               @Param("doDatuma") LocalDate doDatuma);

    @Query("""
            select sum(t.iznos)
            from Transakcija t
            where t.korisnikId = :korisnikId
              and t.vrsta = :vrsta
              and t.datum between :od and :doDatuma
            """)
    BigDecimal ukupno(@Param("korisnikId") Long korisnikId,
                      @Param("vrsta") VrstaTransakcije vrsta,
                      @Param("od") LocalDate od,
                      @Param("doDatuma") LocalDate doDatuma);
}