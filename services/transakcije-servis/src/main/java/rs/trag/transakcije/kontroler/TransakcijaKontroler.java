package rs.trag.transakcije.kontroler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.trag.transakcije.kontroler.dto.TransakcijaOdgovor;
import rs.trag.transakcije.kontroler.dto.TransakcijaZahtev;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;
import rs.trag.transakcije.so.transakcija.BrisanjeTransakcije;
import rs.trag.transakcije.so.transakcija.NovaTransakcija;
import rs.trag.transakcije.so.transakcija.PonistenaTransakcija;
import rs.trag.transakcije.so.transakcija.UnosTransakcije;

@RestController
@RequestMapping("/api/transakcije")
@Patern(naziv = "TemplateMethod", uloga = "Client", instanca = "sistemske-operacije")
public class TransakcijaKontroler {

    private static final String KORISNIK = "X-Korisnik-Id";

    private final OpstaSistemskaOperacija<NovaTransakcija, UnosTransakcije> unesi;
    private final OpstaSistemskaOperacija<BrisanjeTransakcije, PonistenaTransakcija> obrisi;

    public TransakcijaKontroler(OpstaSistemskaOperacija<NovaTransakcija, UnosTransakcije> unesi,
                                OpstaSistemskaOperacija<BrisanjeTransakcije, PonistenaTransakcija> obrisi) {
        this.unesi = unesi;
        this.obrisi = obrisi;
    }

    @PostMapping
    public ResponseEntity<TransakcijaOdgovor> unesi(@RequestHeader(KORISNIK) Long korisnikId,
                                                    @RequestBody TransakcijaZahtev zahtev) {
        NovaTransakcija ulaz = new NovaTransakcija(korisnikId, zahtev.vrsta(), zahtev.iznos(), zahtev.datum(),
                zahtev.opis(), zahtev.novcanikId(), zahtev.kategorijaId());
        return ResponseEntity.status(HttpStatus.CREATED).body(TransakcijaOdgovor.iz(unesi.izvrsi(ulaz)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> obrisi(@RequestHeader(KORISNIK) Long korisnikId, @PathVariable Long id) {
        obrisi.izvrsi(new BrisanjeTransakcije(korisnikId, id));
        return ResponseEntity.noContent().build();
    }
}