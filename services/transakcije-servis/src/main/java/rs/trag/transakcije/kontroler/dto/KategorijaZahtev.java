package rs.trag.transakcije.kontroler.dto;

import rs.trag.transakcije.domen.VrstaTransakcije;

public record KategorijaZahtev(String naziv, VrstaTransakcije vrsta, Long nadkategorijaId) {
}