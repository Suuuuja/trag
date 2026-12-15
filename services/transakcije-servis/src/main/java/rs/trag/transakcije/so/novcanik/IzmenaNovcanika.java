package rs.trag.transakcije.so.novcanik;

import rs.trag.transakcije.domen.TipNovcanika;

public record IzmenaNovcanika(Long novcanikId, Long korisnikId, String naziv, TipNovcanika tip) {
}