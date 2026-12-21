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
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.kontroler.dto.IzmenaKategorijeZahtev;
import rs.trag.transakcije.kontroler.dto.KategorijaOdgovor;
import rs.trag.transakcije.kontroler.dto.KategorijaZahtev;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;
import rs.trag.transakcije.so.kategorija.BrisanjeKategorije;
import rs.trag.transakcije.so.kategorija.IzmenaKategorije;
import rs.trag.transakcije.so.kategorija.NovaKategorija;

@RestController
@RequestMapping("/api/kategorije")
@Patern(naziv = "TemplateMethod", uloga = "Client", instanca = "sistemske-operacije")
public class KategorijaKontroler {

    private static final String KORISNIK = "X-Korisnik-Id";

    private final OpstaSistemskaOperacija<Long, List<Kategorija>> vrati;
    private final OpstaSistemskaOperacija<NovaKategorija, Kategorija> kreiraj;
    private final OpstaSistemskaOperacija<IzmenaKategorije, Kategorija> izmeni;
    private final OpstaSistemskaOperacija<BrisanjeKategorije, Void> obrisi;

    public KategorijaKontroler(OpstaSistemskaOperacija<Long, List<Kategorija>> vrati,
                               OpstaSistemskaOperacija<NovaKategorija, Kategorija> kreiraj,
                               OpstaSistemskaOperacija<IzmenaKategorije, Kategorija> izmeni,
                               OpstaSistemskaOperacija<BrisanjeKategorije, Void> obrisi) {
        this.vrati = vrati;
        this.kreiraj = kreiraj;
        this.izmeni = izmeni;
        this.obrisi = obrisi;
    }

    @GetMapping
    public List<KategorijaOdgovor> sveKategorije(@RequestHeader(KORISNIK) Long korisnikId) {
        return vrati.izvrsi(korisnikId).stream()
                .map(KategorijaOdgovor::iz)
                .toList();
    }

    @PostMapping
    public ResponseEntity<KategorijaOdgovor> kreiraj(@RequestHeader(KORISNIK) Long korisnikId,
                                                     @RequestBody KategorijaZahtev zahtev) {
        NovaKategorija ulaz = new NovaKategorija(korisnikId, zahtev.naziv(), zahtev.vrsta(), zahtev.nadkategorijaId());
        return ResponseEntity.status(HttpStatus.CREATED).body(KategorijaOdgovor.iz(kreiraj.izvrsi(ulaz)));
    }

    @PutMapping("/{id}")
    public KategorijaOdgovor izmeni(@RequestHeader(KORISNIK) Long korisnikId,
                                    @PathVariable Long id,
                                    @RequestBody IzmenaKategorijeZahtev zahtev) {
        return KategorijaOdgovor.iz(izmeni.izvrsi(new IzmenaKategorije(korisnikId, id, zahtev.naziv())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> obrisi(@RequestHeader(KORISNIK) Long korisnikId, @PathVariable Long id) {
        obrisi.izvrsi(new BrisanjeKategorije(korisnikId, id));
        return ResponseEntity.noContent().build();
    }
}