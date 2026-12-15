package rs.trag.transakcije.kontroler;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import rs.trag.transakcije.kontroler.dto.GreskaOdgovor;
import rs.trag.transakcije.so.PrekrsenUgovorException;

@RestControllerAdvice
public class ObradaGresaka {

    @ExceptionHandler(PrekrsenUgovorException.class)
    public ResponseEntity<GreskaOdgovor> prekrsenUgovor(PrekrsenUgovorException izuzetak) {
        return ResponseEntity.status(422).body(new GreskaOdgovor(izuzetak.getMessage()));
    }
}