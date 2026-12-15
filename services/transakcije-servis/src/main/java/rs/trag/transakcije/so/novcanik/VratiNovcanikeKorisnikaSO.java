package rs.trag.transakcije.so.novcanik;

import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class VratiNovcanikeKorisnikaSO extends OpstaSistemskaOperacija<Long, List<Novcanik>> {

    private final NovcanikRepository novcanici;

    public VratiNovcanikeKorisnikaSO(TransactionTemplate transakcija, NovcanikRepository novcanici) {
        super(transakcija);
        this.novcanici = novcanici;
    }

    @Override
    protected void proveriPreduslove(Long korisnikId) {
        zahtevaj(korisnikId != null, "Korisnik je obavezan");
    }

    @Override
    protected List<Novcanik> izvrsiOperaciju(Long korisnikId) {
        return novcanici.findByKorisnikIdOrderByNazivAsc(korisnikId);
    }

    @Override
    protected void proveriPostuslove(Long korisnikId, List<Novcanik> rezultat) {
        zahtevaj(rezultat.stream().allMatch(n -> n.pripada(korisnikId)),
                "Svi vraćeni novčanici moraju pripadati korisniku");
        zahtevaj(rezultat.size() == novcanici.countByKorisnikId(korisnikId),
                "Moraju biti vraćeni svi novčanici korisnika");
    }
}