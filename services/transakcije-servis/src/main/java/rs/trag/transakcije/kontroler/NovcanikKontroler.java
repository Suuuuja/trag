package rs.trag.transakcije.kontroler;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.kontroler.dto.IzmenaNovcanikaZahtev;
import rs.trag.transakcije.kontroler.dto.NovcanikOdgovor;
import rs.trag.transakcije.kontroler.dto.NovcanikZahtev;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;
import rs.trag.transakcije.so.novcanik.BrisanjeNovcanika;
import rs.trag.transakcije.so.novcanik.IzmenaNovcanika;

@RestController
@RequestMapping("/api/novcanici")
@Patern(naziv = "TemplateMethod", uloga = "Client", instanca = "sistemske-operacije")
public class NovcanikKontroler {

    private static final String KORISNIK = "X-Korisnik-Id";

    private final OpstaSistemskaOperacija<Novcanik, Novcanik> kreiraj;
    private final OpstaSistemskaOperacija<IzmenaNovcanika, Novcanik> izmeni;
    private final OpstaSistemskaOperacija<BrisanjeNovcanika, Void> obrisi;
    private final OpstaSistemskaOperacija<Long, List<Novcanik>> vrati;

    public NovcanikKontroler(OpstaSistemskaOperacija<Novcanik, Novcanik> kreiraj,
                             OpstaSistemskaOperacija<IzmenaNovcanika, Novcanik> izmeni,
                             OpstaSistemskaOperacija<BrisanjeNovcanika, Void> obrisi,
                             OpstaSistemskaOperacija<Long, List<Novcanik>> vrati) {
        this.kreiraj = kreiraj;
        this.izmeni = izmeni;
        this.obrisi = obrisi;
        this.vrati = vrati;
    }

    @GetMapping
    public List<NovcanikOdgovor> sviNovcanici(@RequestHeader(KORISNIK) Long korisnikId) {
        return vrati.izvrsi(korisnikId).stream()
                .map(NovcanikOdgovor::iz)
                .toList();
    }

    @PostMapping
    public ResponseEntity<NovcanikOdgovor> kreiraj(@RequestHeader(KORISNIK) Long korisnikId,
                                                   @RequestBody NovcanikZahtev zahtev) {
        Novcanik ulaz = new Novcanik(korisnikId, zahtev.naziv(), zahtev.tip(), zahtev.pocetnoStanje());
        Novcanik rezultat = kreiraj.izvrsi(ulaz);
        return ResponseEntity.status(HttpStatus.CREATED).body(NovcanikOdgovor.iz(rezultat));
    }

    @PutMapping("/{id}")
    public NovcanikOdgovor izmeni(@RequestHeader(KORISNIK) Long korisnikId,
                                  @PathVariable Long id,
                                  @RequestBody IzmenaNovcanikaZahtev zahtev) {
        IzmenaNovcanika ulaz = new IzmenaNovcanika(id, korisnikId, zahtev.naziv(), zahtev.tip());
        return NovcanikOdgovor.iz(izmeni.izvrsi(ulaz));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> obrisi(@RequestHeader(KORISNIK) Long korisnikId,
                                       @PathVariable Long id) {
        obrisi.izvrsi(new BrisanjeNovcanika(id, korisnikId));
        return ResponseEntity.noContent().build();
    }
}