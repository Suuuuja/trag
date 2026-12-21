package rs.trag.transakcije.so.transakcija;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.domen.Transakcija;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.obavestenja.DogadjajTransakcije;
import rs.trag.transakcije.obavestenja.ObjavljivacTransakcija;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.repozitorijum.TransakcijaRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class ObrisiTransakcijuSO extends OpstaSistemskaOperacija<BrisanjeTransakcije, PonistenaTransakcija> {

    private final TransakcijaRepository transakcije;
    private final NovcanikRepository novcanici;
    private final ObjavljivacTransakcija objavljivac;

    public ObrisiTransakcijuSO(TransactionTemplate transakcija, TransakcijaRepository transakcije,
                               NovcanikRepository novcanici, ObjavljivacTransakcija objavljivac) {
        super(transakcija);
        this.transakcije = transakcije;
        this.novcanici = novcanici;
        this.objavljivac = objavljivac;
    }

    @Override
    protected void proveriPreduslove(BrisanjeTransakcije ulaz) {
        zahtevaj(ulaz != null, "Brisanje mora biti zadato");
        zahtevaj(ulaz.korisnikId() != null, "Korisnik je obavezan");
        zahtevaj(ulaz.transakcijaId() != null, "Transakcija je obavezna");
        Transakcija postojeca = transakcije.findById(ulaz.transakcijaId()).orElse(null);
        zahtevaj(postojeca != null, "Transakcija ne postoji");
        zahtevaj(postojeca.pripada(ulaz.korisnikId()), "Transakcija ne pripada korisniku");
        if (postojeca.getVrsta() == VrstaTransakcije.PRIHOD) {
            zahtevaj(postojeca.getNovcanik().getStanje().compareTo(postojeca.getIznos()) >= 0,
                    "Prihod ne može da se obriše jer je novac iz njega već potrošen");
        }
    }

    @Override
    protected PonistenaTransakcija izvrsiOperaciju(BrisanjeTransakcije ulaz) {
        Transakcija transakcija = transakcije.findById(ulaz.transakcijaId()).orElseThrow();
        Novcanik novcanik = transakcija.getNovcanik();
        BigDecimal stanjePre = novcanik.getStanje();
        novcanik.ponisti(transakcija.getVrsta(), transakcija.getIznos());
        novcanici.save(novcanik);
        transakcije.delete(transakcija);
        objavljivac.objavi(DogadjajTransakcije.obrisana(transakcija));
        return new PonistenaTransakcija(transakcija.getId(), transakcija.getVrsta(), transakcija.getIznos(),
                stanjePre, novcanik.getStanje());
    }

    @Override
    protected void proveriPostuslove(BrisanjeTransakcije ulaz, PonistenaTransakcija rezultat) {
        zahtevaj(!transakcije.existsById(ulaz.transakcijaId()), "Transakcija više ne sme postojati");
        BigDecimal ocekivano = rezultat.vrsta() == VrstaTransakcije.TROSAK
                ? rezultat.stanjePre().add(rezultat.iznos())
                : rezultat.stanjePre().subtract(rezultat.iznos());
        zahtevaj(rezultat.stanjePosle().compareTo(ocekivano) == 0,
                "Stanje novčanika mora biti vraćeno tačno za iznos transakcije");
        zahtevaj(rezultat.stanjePosle().signum() >= 0, "Stanje novčanika ne sme biti negativno");
    }
}
