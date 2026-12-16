package rs.trag.transakcije.so.kategorija;

import rs.trag.transakcije.domen.VrstaTransakcije;

public record NovaKategorija(Long korisnikId, String naziv, VrstaTransakcije vrsta, Long nadkategorijaId) {
}