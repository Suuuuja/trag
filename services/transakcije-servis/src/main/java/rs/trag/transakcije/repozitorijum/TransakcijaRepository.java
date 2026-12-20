package rs.trag.transakcije.repozitorijum;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.trag.transakcije.domen.Transakcija;

public interface TransakcijaRepository extends JpaRepository<Transakcija, Long> {

    boolean existsByNovcanik_Id(Long novcanikId);
}