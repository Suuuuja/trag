package rs.trag.transakcije.so.koverta;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Koverta;
import rs.trag.transakcije.koverte.EvidencijaKoverti;
import rs.trag.transakcije.koverte.PregledKoverti;
import rs.trag.transakcije.koverte.PromenaKoverti;
import rs.trag.transakcije.koverte.StanjeKoverte;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.KovertaRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class PremestiNovacSO extends OpstaSistemskaOperacija<Premestanje, PromenaKoverti> {

    private final EvidencijaKoverti evidencija;
    private final KovertaRepository koverte;

    public PremestiNovacSO(TransactionTemplate transakcija, EvidencijaKoverti evidencija,
                           KovertaRepository koverte) {
        super(transakcija);
        this.evidencija = evidencija;
        this.koverte = koverte;
    }

    @Override
    protected void proveriPreduslove(Premestanje ulaz) {
        zahtevaj(ulaz != null, "Premeštanje mora biti zadato");
        zahtevaj(ulaz.korisnikId() != null, "Korisnik je obavezan");
        zahtevaj(ulaz.izKoverteId() != null && ulaz.uKovertuId() != null, "Obe koverte su obavezne");
        zahtevaj(ulaz.iznos() != null && ulaz.iznos().signum() > 0, "Iznos mora biti veći od nule");
        zahtevaj(!ulaz.izKoverteId().equals(ulaz.uKovertuId()), "Izaberite dve različite koverte");
        Koverta iz = koverte.findById(ulaz.izKoverteId()).orElse(null);
        Koverta u = koverte.findById(ulaz.uKovertuId()).orElse(null);
        zahtevaj(iz != null && u != null, "Koverta ne postoji");
        zahtevaj(iz.pripada(ulaz.korisnikId()) && u.pripada(ulaz.korisnikId()), "Koverta ne pripada korisniku");
        zahtevaj(ulaz.iznos().compareTo(iz.getStanje()) <= 0,
                "U koverti " + iz.getNaziv() + " ima samo " + iz.getStanje().toPlainString() + " din");
    }

    @Override
    protected PromenaKoverti izvrsiOperaciju(Premestanje ulaz) {
        PregledKoverti pre = evidencija.pregled(ulaz.korisnikId());
        Koverta iz = koverte.findById(ulaz.izKoverteId()).orElseThrow();
        Koverta u = koverte.findById(ulaz.uKovertuId()).orElseThrow();
        iz.isplati(ulaz.iznos());
        u.uplati(ulaz.iznos());
        koverte.save(iz);
        koverte.save(u);
        return new PromenaKoverti(pre, evidencija.pregled(ulaz.korisnikId()));
    }

    @Override
    protected void proveriPostuslove(Premestanje ulaz, PromenaKoverti rezultat) {
        for (StanjeKoverte posle : rezultat.posle().koverte()) {
            BigDecimal ocekivano = rezultat.pre().stanjeKoverte(posle.id());
            if (posle.id().equals(ulaz.izKoverteId())) {
                ocekivano = ocekivano.subtract(ulaz.iznos());
            } else if (posle.id().equals(ulaz.uKovertuId())) {
                ocekivano = ocekivano.add(ulaz.iznos());
            }
            zahtevaj(posle.stanje().compareTo(ocekivano) == 0,
                    "Koverta " + posle.naziv() + " nije promenjena tačno za premešteni iznos");
        }
        zahtevaj(rezultat.posle().nerasporedjeno().compareTo(rezultat.pre().nerasporedjeno()) == 0,
                "Premeštanje ne sme da promeni neraspoređeni novac");
    }
}
