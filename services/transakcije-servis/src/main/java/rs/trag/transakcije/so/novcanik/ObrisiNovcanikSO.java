package rs.trag.transakcije.so.novcanik;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.repozitorijum.TransakcijaRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class ObrisiNovcanikSO extends OpstaSistemskaOperacija<BrisanjeNovcanika, Void> {

    private final NovcanikRepository novcanici;
    private final TransakcijaRepository transakcije;

    public ObrisiNovcanikSO(TransactionTemplate transakcija, NovcanikRepository novcanici,
                            TransakcijaRepository transakcije) {
        super(transakcija);
        this.novcanici = novcanici;
        this.transakcije = transakcije;
    }

    @Override
    protected void proveriPreduslove(BrisanjeNovcanika ulaz) {
        zahtevaj(ulaz != null, "Brisanje mora biti zadato");
        zahtevaj(ulaz.novcanikId() != null, "Novčanik je obavezan");
        zahtevaj(ulaz.korisnikId() != null, "Korisnik je obavezan");
        Novcanik postojeci = novcanici.findById(ulaz.novcanikId()).orElse(null);
        zahtevaj(postojeci != null, "Novčanik ne postoji");
        zahtevaj(postojeci.pripada(ulaz.korisnikId()), "Novčanik ne pripada korisniku");
        zahtevaj(postojeci.getStanje().signum() == 0,
                "Novčanik koji ima novca ne može da se obriše");
        zahtevaj(!transakcije.existsByNovcanik_Id(ulaz.novcanikId()),
                "Novčanik koji ima transakcije ne može da se obriše");
    }

    @Override
    protected Void izvrsiOperaciju(BrisanjeNovcanika ulaz) {
        novcanici.deleteById(ulaz.novcanikId());
        return null;
    }

    @Override
    protected void proveriPostuslove(BrisanjeNovcanika ulaz, Void rezultat) {
        zahtevaj(!novcanici.existsById(ulaz.novcanikId()),
                "Novčanik više ne sme postojati");
    }
}