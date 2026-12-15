package rs.trag.transakcije.kontroler.dto;

import rs.trag.transakcije.domen.TipNovcanika;

public record IzmenaNovcanikaZahtev(String naziv, TipNovcanika tip) {
}