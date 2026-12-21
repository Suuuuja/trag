package rs.trag.transakcije.obavestenja;

import rs.trag.transakcije.paterni.Patern;

@Patern(naziv = "Observer", uloga = "ConcreteSubject", instanca = "posle-transakcije")
public class ObjavljivacTransakcija extends SubjekatTransakcija {

    public void objavi(DogadjajTransakcije dogadjaj) {
        obavesti(dogadjaj);
    }
}
