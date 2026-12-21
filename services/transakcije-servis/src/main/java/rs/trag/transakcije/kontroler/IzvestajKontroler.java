package rs.trag.transakcije.kontroler;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.potrosnja.PotrosnjaKategorije;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;
import rs.trag.transakcije.so.izvestaj.PeriodPotrosnje;

@RestController
@RequestMapping("/api/izvestaji")
@Patern(naziv = "TemplateMethod", uloga = "Client", instanca = "sistemske-operacije")
public class IzvestajKontroler {

    private static final String KORISNIK = "X-Korisnik-Id";

    private final OpstaSistemskaOperacija<PeriodPotrosnje, List<PotrosnjaKategorije>> potrosnja;

    public IzvestajKontroler(OpstaSistemskaOperacija<PeriodPotrosnje, List<PotrosnjaKategorije>> potrosnja) {
        this.potrosnja = potrosnja;
    }

    @GetMapping("/potrosnja")
    public List<PotrosnjaKategorije> potrosnja(
            @RequestHeader(KORISNIK) Long korisnikId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
            @RequestParam("do") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate doDatuma) {
        return potrosnja.izvrsi(new PeriodPotrosnje(korisnikId, od, doDatuma));
    }
}