package rs.trag.transakcije.obavestenja;

import rs.trag.transakcije.paterni.Patern;

@Patern(naziv = "Observer", uloga = "Observer", instanca = "posle-transakcije")
public interface PosmatracTransakcija {

    void azuriraj(DogadjajTransakcije dogadjaj);
}
