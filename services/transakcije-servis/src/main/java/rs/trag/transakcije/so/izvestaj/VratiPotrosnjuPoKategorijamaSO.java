package rs.trag.transakcije.so.izvestaj;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.potrosnja.CvorKategorije;
import rs.trag.transakcije.potrosnja.OpisKategorije;
import rs.trag.transakcije.potrosnja.PotrosnjaKategorije;
import rs.trag.transakcije.potrosnja.StabloKategorija;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.repozitorijum.TransakcijaRepository;
import rs.trag.transakcije.repozitorijum.ZbirKategorije;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
@Patern(naziv = "Composite", uloga = "Client", instanca = "potrosnja-po-kategorijama")
public class VratiPotrosnjuPoKategorijamaSO
        extends OpstaSistemskaOperacija<PeriodPotrosnje, List<PotrosnjaKategorije>> {

    private final KategorijaRepository kategorije;
    private final TransakcijaRepository transakcije;

    public VratiPotrosnjuPoKategorijamaSO(TransactionTemplate transakcija, KategorijaRepository kategorije,
                                          TransakcijaRepository transakcije) {
        super(transakcija);
        this.kategorije = kategorije;
        this.transakcije = transakcije;
    }

    @Override
    protected void proveriPreduslove(PeriodPotrosnje ulaz) {
        zahtevaj(ulaz != null, "Period mora biti zadat");
        zahtevaj(ulaz.korisnikId() != null, "Korisnik je obavezan");
        zahtevaj(ulaz.od() != null && ulaz.doDatuma() != null, "Period mora imati početak i kraj");
        zahtevaj(!ulaz.od().isAfter(ulaz.doDatuma()), "Datum \"od\" ne sme biti posle datuma \"do\"");
    }

    @Override
    protected List<PotrosnjaKategorije> izvrsiOperaciju(PeriodPotrosnje ulaz) {
        List<OpisKategorije> opisi = kategorije.findByKorisnikIdOrderByNazivAsc(ulaz.korisnikId()).stream()
                .filter(k -> k.getVrsta() == VrstaTransakcije.TROSAK)
                .map(k -> new OpisKategorije(k.getId(), k.getNadkategorijaId(), k.getNaziv()))
                .toList();
        Map<Long, BigDecimal> direktno = direktniZbirovi(ulaz);
        List<PotrosnjaKategorije> rezultat = new ArrayList<>();
        for (CvorKategorije koren : StabloKategorija.izgradi(opisi, direktno)) {
            rezultat.add(koren.potrosnja());
        }
        return rezultat;
    }

    @Override
    protected void proveriPostuslove(PeriodPotrosnje ulaz, List<PotrosnjaKategorije> rezultat) {
        Map<Long, BigDecimal> direktno = direktniZbirovi(ulaz);
        zahtevaj(rezultat.stream().allMatch(koren -> zbirJeTacan(koren, direktno)),
                "Zbir kategorije mora biti jednak njenim direktnim troškovima i zbirovima podkategorija");
        BigDecimal ukupnoUBazi = transakcije.ukupno(ulaz.korisnikId(), VrstaTransakcije.TROSAK,
                ulaz.od(), ulaz.doDatuma());
        BigDecimal ocekivano = ukupnoUBazi == null ? BigDecimal.ZERO : ukupnoUBazi;
        BigDecimal zbirKorena = rezultat.stream()
                .map(PotrosnjaKategorije::ukupno)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        zahtevaj(zbirKorena.compareTo(ocekivano) == 0,
                "Zbir glavnih kategorija mora biti jednak ukupnim troškovima u periodu");
    }

    private Map<Long, BigDecimal> direktniZbirovi(PeriodPotrosnje ulaz) {
        Map<Long, BigDecimal> zbirovi = new HashMap<>();
        for (ZbirKategorije zbir : transakcije.zbiroviPoKategorijama(ulaz.korisnikId(), VrstaTransakcije.TROSAK,
                ulaz.od(), ulaz.doDatuma())) {
            zbirovi.put(zbir.kategorijaId(), zbir.zbir());
        }
        return zbirovi;
    }

    private boolean zbirJeTacan(PotrosnjaKategorije cvor, Map<Long, BigDecimal> direktno) {
        BigDecimal ocekivano = direktno.getOrDefault(cvor.kategorijaId(), BigDecimal.ZERO);
        for (PotrosnjaKategorije podkategorija : cvor.podkategorije()) {
            if (!zbirJeTacan(podkategorija, direktno)) {
                return false;
            }
            ocekivano = ocekivano.add(podkategorija.ukupno());
        }
        return cvor.ukupno().compareTo(ocekivano) == 0;
    }
}