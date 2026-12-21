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
public class VratiUNerasporedjenoSO extends OpstaSistemskaOperacija<Povracaj, PromenaKoverti> {

    private final EvidencijaKoverti evidencija;
    private final KovertaRepository koverte;

    public VratiUNerasporedjenoSO(TransactionTemplate transakcija, EvidencijaKoverti evidencija,
                                  KovertaRepository koverte) {
        super(transakcija);
        this.evidencija = evidencija;
        this.koverte = koverte;
    }

    @Override
    protected void proveriPreduslove(Povracaj ulaz) {
        zahtevaj(ulaz != null, "Povraćaj mora biti zadat");
        zahtevaj(ulaz.korisnikId() != null, "Korisnik je obavezan");
        zahtevaj(ulaz.kovertaId() != null, "Koverta je obavezna");
        zahtevaj(ulaz.iznos() != null && ulaz.iznos().signum() > 0, "Iznos mora biti veći od nule");
        Koverta koverta = koverte.findById(ulaz.kovertaId()).orElse(null);
        zahtevaj(koverta != null, "Koverta ne postoji");
        zahtevaj(koverta.pripada(ulaz.korisnikId()), "Koverta ne pripada korisniku");
        zahtevaj(ulaz.iznos().compareTo(koverta.getStanje()) <= 0,
                "U koverti " + koverta.getNaziv() + " ima samo " + koverta.getStanje().toPlainString() + " din");
    }

    @Override
    protected PromenaKoverti izvrsiOperaciju(Povracaj ulaz) {
        PregledKoverti pre = evidencija.pregled(ulaz.korisnikId());
        Koverta koverta = koverte.findById(ulaz.kovertaId()).orElseThrow();
        koverta.isplati(ulaz.iznos());
        koverte.save(koverta);
        return new PromenaKoverti(pre, evidencija.pregled(ulaz.korisnikId()));
    }

    @Override
    protected void proveriPostuslove(Povracaj ulaz, PromenaKoverti rezultat) {
        for (StanjeKoverte posle : rezultat.posle().koverte()) {
            BigDecimal ocekivano = rezultat.pre().stanjeKoverte(posle.id());
            if (posle.id().equals(ulaz.kovertaId())) {
                ocekivano = ocekivano.subtract(ulaz.iznos());
            }
            zahtevaj(posle.stanje().compareTo(ocekivano) == 0,
                    "Koverta " + posle.naziv() + " nije promenjena tačno za vraćeni iznos");
        }
        zahtevaj(rezultat.posle().nerasporedjeno()
                        .compareTo(rezultat.pre().nerasporedjeno().add(ulaz.iznos())) == 0,
                "Neraspoređeni novac mora biti uvećan za vraćeni iznos");
    }
}
