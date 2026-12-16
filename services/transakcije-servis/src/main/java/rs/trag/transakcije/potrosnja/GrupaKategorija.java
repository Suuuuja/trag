package rs.trag.transakcije.potrosnja;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import rs.trag.transakcije.paterni.Patern;

@Patern(naziv = "Composite", uloga = "Composite", instanca = "potrosnja-po-kategorijama")
public class GrupaKategorija extends CvorKategorije {

    private final List<CvorKategorije> deca = new ArrayList<>();

    public GrupaKategorija(Long kategorijaId, String naziv, BigDecimal direktno) {
        super(kategorijaId, naziv, direktno);
    }

    public void dodaj(CvorKategorije dete) {
        deca.add(dete);
    }

    public void ukloni(CvorKategorije dete) {
        deca.remove(dete);
    }

    public CvorKategorije dete(int indeks) {
        return deca.get(indeks);
    }

    @Override
    public PotrosnjaKategorije potrosnja() {
        List<PotrosnjaKategorije> podkategorije = propagiraj();
        BigDecimal ukupno = direktno();
        for (PotrosnjaKategorije podkategorija : podkategorije) {
            ukupno = ukupno.add(podkategorija.ukupno());
        }
        return new PotrosnjaKategorije(kategorijaId(), naziv(), ukupno, podkategorije);
    }

    private List<PotrosnjaKategorije> propagiraj() {
        List<PotrosnjaKategorije> rezultati = new ArrayList<>();
        for (CvorKategorije dete : deca) {
            rezultati.add(dete.potrosnja());
        }
        return rezultati;
    }
}