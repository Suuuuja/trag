package rs.trag.transakcije.so.koverta;

import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Koverta;
import rs.trag.transakcije.koverte.EvidencijaKoverti;
import rs.trag.transakcije.koverte.PregledKoverti;
import rs.trag.transakcije.koverte.Pozajmica;
import rs.trag.transakcije.koverte.PromenaKoverti;
import rs.trag.transakcije.koverte.StanjeKoverte;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.KovertaRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class PokrijManjakSO extends OpstaSistemskaOperacija<Pokrivanje, PromenaKoverti> {

    private final EvidencijaKoverti evidencija;
    private final KovertaRepository koverte;

    public PokrijManjakSO(TransactionTemplate transakcija, EvidencijaKoverti evidencija,
                          KovertaRepository koverte) {
        super(transakcija);
        this.evidencija = evidencija;
        this.koverte = koverte;
    }

    @Override
    protected void proveriPreduslove(Pokrivanje ulaz) {
        zahtevaj(ulaz != null, "Pokrivanje mora biti zadato");
        zahtevaj(ulaz.korisnikId() != null, "Korisnik je obavezan");
        zahtevaj(ulaz.kovertaId() != null, "Koverta je obavezna");
        Koverta koverta = koverte.findById(ulaz.kovertaId()).orElse(null);
        zahtevaj(koverta != null, "Koverta ne postoji");
        zahtevaj(koverta.pripada(ulaz.korisnikId()), "Koverta ne pripada korisniku");
        zahtevaj(koverta.getStanje().signum() < 0, "Koverta " + koverta.getNaziv() + " nije u minusu");
        zahtevaj(!evidencija.predlogPokrivanja(koverta).isEmpty(),
                "Nijedna druga koverta nema slobodnog novca za pokrivanje");
    }

    @Override
    protected PromenaKoverti izvrsiOperaciju(Pokrivanje ulaz) {
        PregledKoverti pre = evidencija.pregled(ulaz.korisnikId());
        Koverta koverta = koverte.findById(ulaz.kovertaId()).orElseThrow();
        List<Pozajmica> predlog = evidencija.predlogPokrivanja(koverta);
        for (Pozajmica pozajmica : predlog) {
            pozajmica.iz().isplati(pozajmica.iznos());
            koverta.uplati(pozajmica.iznos());
            koverte.save(pozajmica.iz());
        }
        koverte.save(koverta);
        return new PromenaKoverti(pre, evidencija.pregled(ulaz.korisnikId()));
    }

    @Override
    protected void proveriPostuslove(Pokrivanje ulaz, PromenaKoverti rezultat) {
        zahtevaj(rezultat.posle().nerasporedjeno().compareTo(rezultat.pre().nerasporedjeno()) == 0,
                "Pokrivanje ne sme da promeni neraspoređeni novac");
        zahtevaj(rezultat.posle().zbirKoverti().compareTo(rezultat.pre().zbirKoverti()) == 0,
                "Pokrivanje ne sme da promeni ukupan novac u kovertama");
        zahtevaj(rezultat.posle().stanjeKoverte(ulaz.kovertaId())
                        .compareTo(rezultat.pre().stanjeKoverte(ulaz.kovertaId())) > 0,
                "Koverta u minusu mora biti uvećana");
        for (StanjeKoverte posle : rezultat.posle().koverte()) {
            if (!posle.id().equals(ulaz.kovertaId())) {
                zahtevaj(posle.stanje().compareTo(rezultat.pre().stanjeKoverte(posle.id())) <= 0,
                        "Pri pokrivanju nijedna druga koverta ne sme biti uvećana");
            }
        }
    }
}
