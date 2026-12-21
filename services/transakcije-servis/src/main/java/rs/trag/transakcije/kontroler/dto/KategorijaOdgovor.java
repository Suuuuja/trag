package rs.trag.transakcije.kontroler.dto;

import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.domen.VrstaTransakcije;

public record KategorijaOdgovor(Long id, String naziv, VrstaTransakcije vrsta, Long nadkategorijaId) {

    public static KategorijaOdgovor iz(Kategorija kategorija) {
        return new KategorijaOdgovor(kategorija.getId(), kategorija.getNaziv(),
                kategorija.getVrsta(), kategorija.getNadkategorijaId());
    }
}