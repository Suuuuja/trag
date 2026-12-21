package rs.trag.transakcije.so.koverta;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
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
public class RasporediNovacSO extends OpstaSistemskaOperacija<Raspodela, PromenaKoverti> {

    private final EvidencijaKoverti evidencija;
    private final KovertaRepository koverte;

    public RasporediNovacSO(TransactionTemplate transakcija, EvidencijaKoverti evidencija,
                            KovertaRepository koverte) {
        super(transakcija);
        this.evidencija = evidencija;
        this.koverte = koverte;
    }

    @Override
    protected void proveriPreduslove(Raspodela ulaz) {
        zahtevaj(ulaz != null, "Raspodela mora biti zadata");
        zahtevaj(ulaz.korisnikId() != null, "Korisnik je obavezan");
        zahtevaj(ulaz.stavke() != null && !ulaz.stavke().isEmpty(), "Izaberite bar jednu kovertu");
        Set<Long> vidjene = new HashSet<>();
        BigDecimal zbir = BigDecimal.ZERO;
        for (StavkaRaspodele stavka : ulaz.stavke()) {
            zahtevaj(stavka != null && stavka.kovertaId() != null, "Koverta je obavezna");
            zahtevaj(stavka.iznos() != null && stavka.iznos().signum() > 0, "Svaki iznos mora biti veći od nule");
            zahtevaj(vidjene.add(stavka.kovertaId()), "Ista koverta je izabrana više puta");
            Koverta koverta = koverte.findById(stavka.kovertaId()).orElse(null);
            zahtevaj(koverta != null, "Koverta ne postoji");
            zahtevaj(koverta.pripada(ulaz.korisnikId()), "Koverta ne pripada korisniku");
            zbir = zbir.add(stavka.iznos());
        }
        BigDecimal slobodno = evidencija.nerasporedjeno(ulaz.korisnikId());
        zahtevaj(zbir.compareTo(slobodno) <= 0,
                "Neraspoređeno je samo " + slobodno.toPlainString() + " din, a pokušano je da se rasporedi "
                        + zbir.toPlainString() + " din");
    }

    @Override
    protected PromenaKoverti izvrsiOperaciju(Raspodela ulaz) {
        PregledKoverti pre = evidencija.pregled(ulaz.korisnikId());
        for (StavkaRaspodele stavka : ulaz.stavke()) {
            Koverta koverta = koverte.findById(stavka.kovertaId()).orElseThrow();
            koverta.uplati(stavka.iznos());
            koverte.save(koverta);
        }
        return new PromenaKoverti(pre, evidencija.pregled(ulaz.korisnikId()));
    }

    @Override
    protected void proveriPostuslove(Raspodela ulaz, PromenaKoverti rezultat) {
        Map<Long, BigDecimal> iznosi = new HashMap<>();
        BigDecimal zbir = BigDecimal.ZERO;
        for (StavkaRaspodele stavka : ulaz.stavke()) {
            iznosi.put(stavka.kovertaId(), stavka.iznos());
            zbir = zbir.add(stavka.iznos());
        }
        for (StanjeKoverte posle : rezultat.posle().koverte()) {
            BigDecimal ocekivano = rezultat.pre().stanjeKoverte(posle.id())
                    .add(iznosi.getOrDefault(posle.id(), BigDecimal.ZERO));
            zahtevaj(posle.stanje().compareTo(ocekivano) == 0,
                    "Koverta " + posle.naziv() + " mora biti uvećana tačno za raspoređeni iznos");
        }
        zahtevaj(rezultat.posle().nerasporedjeno()
                        .compareTo(rezultat.pre().nerasporedjeno().subtract(zbir)) == 0,
                "Neraspoređeni novac mora biti umanjen za zbir raspoređenih iznosa");
    }
}
