package rs.trag.transakcije.kontroler;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.trag.transakcije.domen.Upozorenje;
import rs.trag.transakcije.kontroler.dto.PovracajZahtev;
import rs.trag.transakcije.kontroler.dto.PremestanjeZahtev;
import rs.trag.transakcije.kontroler.dto.RaspodelaZahtev;
import rs.trag.transakcije.kontroler.dto.UpozorenjeOdgovor;
import rs.trag.transakcije.koverte.PregledKoverti;
import rs.trag.transakcije.koverte.PromenaKoverti;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;
import rs.trag.transakcije.so.koverta.Pokrivanje;
import rs.trag.transakcije.so.koverta.Povracaj;
import rs.trag.transakcije.so.koverta.Premestanje;
import rs.trag.transakcije.so.koverta.Raspodela;

@RestController
@RequestMapping("/api")
@Patern(naziv = "TemplateMethod", uloga = "Client", instanca = "sistemske-operacije")
public class KovertaKontroler {

    private static final String KORISNIK = "X-Korisnik-Id";

    private final OpstaSistemskaOperacija<Long, PregledKoverti> vrati;
    private final OpstaSistemskaOperacija<Raspodela, PromenaKoverti> rasporedi;
    private final OpstaSistemskaOperacija<Premestanje, PromenaKoverti> premesti;
    private final OpstaSistemskaOperacija<Povracaj, PromenaKoverti> vratiUNerasporedjeno;
    private final OpstaSistemskaOperacija<Pokrivanje, PromenaKoverti> pokrijManjak;
    private final OpstaSistemskaOperacija<Long, List<Upozorenje>> upozorenja;

    public KovertaKontroler(OpstaSistemskaOperacija<Long, PregledKoverti> vrati,
                            OpstaSistemskaOperacija<Raspodela, PromenaKoverti> rasporedi,
                            OpstaSistemskaOperacija<Premestanje, PromenaKoverti> premesti,
                            OpstaSistemskaOperacija<Povracaj, PromenaKoverti> vratiUNerasporedjeno,
                            OpstaSistemskaOperacija<Pokrivanje, PromenaKoverti> pokrijManjak,
                            OpstaSistemskaOperacija<Long, List<Upozorenje>> upozorenja) {
        this.vrati = vrati;
        this.rasporedi = rasporedi;
        this.premesti = premesti;
        this.vratiUNerasporedjeno = vratiUNerasporedjeno;
        this.pokrijManjak = pokrijManjak;
        this.upozorenja = upozorenja;
    }

    @GetMapping("/koverte")
    public PregledKoverti koverte(@RequestHeader(KORISNIK) Long korisnikId) {
        return vrati.izvrsi(korisnikId);
    }

    @PostMapping("/koverte/raspodela")
    public PregledKoverti rasporedi(@RequestHeader(KORISNIK) Long korisnikId,
                                    @RequestBody RaspodelaZahtev zahtev) {
        return rasporedi.izvrsi(new Raspodela(korisnikId, zahtev.stavke())).posle();
    }

    @PostMapping("/koverte/premestanje")
    public PregledKoverti premesti(@RequestHeader(KORISNIK) Long korisnikId,
                                   @RequestBody PremestanjeZahtev zahtev) {
        return premesti.izvrsi(new Premestanje(korisnikId, zahtev.izKoverteId(), zahtev.uKovertuId(),
                zahtev.iznos())).posle();
    }

    @PostMapping("/koverte/povracaj")
    public PregledKoverti vratiUNerasporedjeno(@RequestHeader(KORISNIK) Long korisnikId,
                                               @RequestBody PovracajZahtev zahtev) {
        return vratiUNerasporedjeno.izvrsi(new Povracaj(korisnikId, zahtev.kovertaId(), zahtev.iznos())).posle();
    }

    @PostMapping("/koverte/{id}/pokrivanje")
    public PregledKoverti pokrijManjak(@RequestHeader(KORISNIK) Long korisnikId, @PathVariable Long id) {
        return pokrijManjak.izvrsi(new Pokrivanje(korisnikId, id)).posle();
    }

    @GetMapping("/upozorenja")
    public List<UpozorenjeOdgovor> upozorenja(@RequestHeader(KORISNIK) Long korisnikId) {
        return upozorenja.izvrsi(korisnikId).stream().map(UpozorenjeOdgovor::iz).toList();
    }
}
