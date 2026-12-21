package rs.trag.transakcije.obavestenja;

import java.util.ArrayList;
import java.util.List;
import rs.trag.transakcije.paterni.Patern;

@Patern(naziv = "Observer", uloga = "Subject", instanca = "posle-transakcije")
public abstract class SubjekatTransakcija {

    private final List<PosmatracTransakcija> posmatraci = new ArrayList<>();

    public void prijavi(PosmatracTransakcija posmatrac) {
        posmatraci.add(posmatrac);
    }

    public void odjavi(PosmatracTransakcija posmatrac) {
        posmatraci.remove(posmatrac);
    }

    public List<PosmatracTransakcija> posmatraci() {
        return List.copyOf(posmatraci);
    }

    protected void obavesti(DogadjajTransakcije dogadjaj) {
        for (PosmatracTransakcija posmatrac : posmatraci) {
            posmatrac.azuriraj(dogadjaj);
        }
    }
}
