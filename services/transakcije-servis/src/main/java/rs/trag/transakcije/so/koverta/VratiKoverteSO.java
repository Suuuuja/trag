package rs.trag.transakcije.so.koverta;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.koverte.EvidencijaKoverti;
import rs.trag.transakcije.koverte.PregledKoverti;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.repozitorijum.KovertaRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class VratiKoverteSO extends OpstaSistemskaOperacija<Long, PregledKoverti> {

    private final EvidencijaKoverti evidencija;
    private final KovertaRepository koverte;
    private final KategorijaRepository kategorije;

    public VratiKoverteSO(TransactionTemplate transakcija, EvidencijaKoverti evidencija,
                          KovertaRepository koverte, KategorijaRepository kategorije) {
        super(transakcija);
        this.evidencija = evidencija;
        this.koverte = koverte;
        this.kategorije = kategorije;
    }

    @Override
    protected void proveriPreduslove(Long korisnikId) {
        zahtevaj(korisnikId != null, "Korisnik je obavezan");
    }

    @Override
    protected PregledKoverti izvrsiOperaciju(Long korisnikId) {
        evidencija.obezbediSve(korisnikId);
        return evidencija.pregled(korisnikId);
    }

    @Override
    protected void proveriPostuslove(Long korisnikId, PregledKoverti rezultat) {
        zahtevaj(koverte.countByKorisnikIdAndStednjaTrue(korisnikId) == 1,
                "Korisnik mora imati tačno jednu kovertu Štednja");
        zahtevaj(kategorije.findByKorisnikIdOrderByNazivAsc(korisnikId).stream()
                        .filter(EvidencijaKoverti::jeGlavnaKategorijaTroska)
                        .allMatch(k -> koverte.existsByKategorija_Id(k.getId())),
                "Svaka glavna kategorija troška mora imati kovertu");
        zahtevaj(rezultat.koverte().size() == koverte.findByKorisnikIdOrderByIdAsc(korisnikId).size(),
                "Moraju biti vraćene sve koverte korisnika");
        zahtevaj(rezultat.zbirKoverti().add(rezultat.nerasporedjeno())
                        .compareTo(evidencija.ukupnoUNovcanicima(korisnikId)) == 0,
                "Koverte i neraspoređeni novac zajedno moraju biti jednaki novcu u novčanicima");
    }
}
