package rs.trag.transakcije.kontroler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import rs.trag.transakcije.kontroler.dto.GreskaOdgovor;
import rs.trag.transakcije.so.PrekrsenUgovorException;

@RestControllerAdvice
public class ObradaGresaka {

    @ExceptionHandler(PrekrsenUgovorException.class)
    public ResponseEntity<GreskaOdgovor> prekrsenUgovor(PrekrsenUgovorException izuzetak) {
        return ResponseEntity.status(422).body(new GreskaOdgovor(izuzetak.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<GreskaOdgovor> neispravnoTelo(HttpMessageNotReadableException izuzetak) {
        return losZahtev("Telo zahteva nije ispravno zapisano. Proverite zagrade, navodnike, nazive polja "
                + "i da su brojevi i datumi upisani u ispravnom obliku.");
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<GreskaOdgovor> nedostajeZaglavlje(MissingRequestHeaderException izuzetak) {
        return losZahtev("Nedostaje zaglavlje " + izuzetak.getHeaderName());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<GreskaOdgovor> nedostajeParametar(MissingServletRequestParameterException izuzetak) {
        return losZahtev("Nedostaje parametar " + izuzetak.getParameterName());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<GreskaOdgovor> pogresnaVrednost(MethodArgumentTypeMismatchException izuzetak) {
        return losZahtev("Neispravna vrednost za " + izuzetak.getName() + ": " + izuzetak.getValue());
    }

    private ResponseEntity<GreskaOdgovor> losZahtev(String poruka) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new GreskaOdgovor(poruka));
    }
}
