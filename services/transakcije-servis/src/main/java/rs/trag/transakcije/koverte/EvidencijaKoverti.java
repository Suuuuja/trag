package rs.trag.transakcije.koverte;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.domen.Koverta;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.repozitorijum.KovertaRepository;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;

@Component
public class EvidencijaKoverti {

    private final KovertaRepository koverte;
    private final KategorijaRepository kategorije;
    private final NovcanikRepository novcanici;

    public EvidencijaKoverti(KovertaRepository koverte, KategorijaRepository kategorije,
                             NovcanikRepository novcanici) {
        this.koverte = koverte;
        this.kategorije = kategorije;
        this.novcanici = novcanici;
    }

    public void obezbediSve(Long korisnikId) {
        if (!koverte.existsByKorisnikIdAndStednjaTrue(korisnikId)) {
            koverte.save(Koverta.stednja(korisnikId));
        }
        for (Kategorija kategorija : kategorije.findByKorisnikIdOrderByNazivAsc(korisnikId)) {
            if (jeGlavnaKategorijaTroska(kategorija) && !koverte.existsByKategorija_Id(kategorija.getId())) {
                koverte.save(Koverta.za(kategorija));
            }
        }
    }

    public Koverta zaKategoriju(Kategorija kategorija) {
        Kategorija glavna = kategorija.glavnaKategorija();
        return koverte.findByKategorija_Id(glavna.getId())
                .orElseGet(() -> koverte.save(Koverta.za(glavna)));
    }

    public BigDecimal nerasporedjeno(Long korisnikId) {
        return ukupnoUNovcanicima(korisnikId).subtract(nulaAkoNema(koverte.ukupnoStanje(korisnikId)));
    }

    public BigDecimal ukupnoUNovcanicima(Long korisnikId) {
        return nulaAkoNema(novcanici.ukupnoStanje(korisnikId));
    }

    public PregledKoverti pregled(Long korisnikId) {
        List<StanjeKoverte> stanja = koverte.findByKorisnikIdOrderByIdAsc(korisnikId).stream()
                .sorted(Comparator.comparing(Koverta::isStednja)
                        .thenComparing(Koverta::getNaziv))
                .map(StanjeKoverte::iz)
                .toList();
        return new PregledKoverti(stanja, nerasporedjeno(korisnikId));
    }

    public List<Pozajmica> predlogPokrivanja(Koverta koverta) {
        BigDecimal manjak = koverta.getStanje().negate().max(BigDecimal.ZERO);
        List<Koverta> izvori = koverte.findByKorisnikIdOrderByIdAsc(koverta.getKorisnikId()).stream()
                .filter(k -> !k.getId().equals(koverta.getId()))
                .filter(k -> k.getStanje().signum() > 0)
                .sorted(Comparator.comparing(Koverta::isStednja)
                        .thenComparing(Koverta::getStanje, Comparator.reverseOrder()))
                .toList();
        List<Pozajmica> predlog = new ArrayList<>();
        for (Koverta izvor : izvori) {
            if (manjak.signum() == 0) {
                break;
            }
            BigDecimal uzeto = manjak.min(izvor.getStanje());
            predlog.add(new Pozajmica(izvor, uzeto));
            manjak = manjak.subtract(uzeto);
        }
        return predlog;
    }

    public static boolean jeGlavnaKategorijaTroska(Kategorija kategorija) {
        return kategorija.getNadkategorija() == null && kategorija.getVrsta() == VrstaTransakcije.TROSAK;
    }

    private static BigDecimal nulaAkoNema(BigDecimal iznos) {
        return iznos == null ? BigDecimal.ZERO : iznos;
    }
}
