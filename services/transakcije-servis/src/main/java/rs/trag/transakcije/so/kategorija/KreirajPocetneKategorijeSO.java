package rs.trag.transakcije.so.kategorija;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class KreirajPocetneKategorijeSO extends OpstaSistemskaOperacija<Long, Void> {

    private final KategorijaRepository kategorije;

    public KreirajPocetneKategorijeSO(TransactionTemplate transakcija, KategorijaRepository kategorije) {
        super(transakcija);
        this.kategorije = kategorije;
    }

    @Override
    protected void proveriPreduslove(Long korisnikId) {
        zahtevaj(korisnikId != null, "Korisnik je obavezan");
        zahtevaj(!kategorije.existsByKorisnikId(korisnikId), "Korisnik već ima kategorije");
    }

    @Override
    protected Void izvrsiOperaciju(Long korisnikId) {
        for (PocetneKategorije.Grana grana : PocetneKategorije.TROSKOVI) {
            Kategorija glavna = kategorije.save(
                    Kategorija.glavna(korisnikId, grana.naziv(), VrstaTransakcije.TROSAK));
            for (String podkategorija : grana.podkategorije()) {
                kategorije.save(Kategorija.podkategorija(podkategorija, glavna));
            }
        }
        for (String prihod : PocetneKategorije.PRIHODI) {
            kategorije.save(Kategorija.glavna(korisnikId, prihod, VrstaTransakcije.PRIHOD));
        }
        return null;
    }

    @Override
    protected void proveriPostuslove(Long korisnikId, Void rezultat) {
        zahtevaj(kategorije.countByKorisnikId(korisnikId) == PocetneKategorije.ukupnoKategorija(),
                "Korisnik mora imati sve kategorije iz početnog skupa");
        zahtevaj(kategorije.findByKorisnikIdOrderByNazivAsc(korisnikId).stream()
                        .allMatch(k -> k.getNadkategorija() == null
                                || k.getVrsta() == k.getNadkategorija().getVrsta()),
                "Svaka podkategorija mora biti iste vrste kao nadkategorija");
    }
}