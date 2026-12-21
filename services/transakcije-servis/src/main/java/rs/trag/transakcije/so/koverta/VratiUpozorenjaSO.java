package rs.trag.transakcije.so.koverta;

import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Upozorenje;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.UpozorenjeRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class VratiUpozorenjaSO extends OpstaSistemskaOperacija<Long, List<Upozorenje>> {

    private final UpozorenjeRepository upozorenja;

    public VratiUpozorenjaSO(TransactionTemplate transakcija, UpozorenjeRepository upozorenja) {
        super(transakcija);
        this.upozorenja = upozorenja;
    }

    @Override
    protected void proveriPreduslove(Long korisnikId) {
        zahtevaj(korisnikId != null, "Korisnik je obavezan");
    }

    @Override
    protected List<Upozorenje> izvrsiOperaciju(Long korisnikId) {
        return upozorenja.findByKorisnikIdOrderByVremeDescIdDesc(korisnikId);
    }

    @Override
    protected void proveriPostuslove(Long korisnikId, List<Upozorenje> rezultat) {
        zahtevaj(rezultat.stream().allMatch(u -> u.pripada(korisnikId)),
                "Sva vraćena upozorenja moraju pripadati korisniku");
    }
}
