package rs.trag.transakcije.potrosnja;

import java.math.BigDecimal;
import java.util.List;
import rs.trag.transakcije.paterni.Patern;

@Patern(naziv = "Composite", uloga = "Leaf", instanca = "potrosnja-po-kategorijama")
public class ListKategorije extends CvorKategorije {

    public ListKategorije(Long kategorijaId, String naziv, BigDecimal direktno) {
        super(kategorijaId, naziv, direktno);
    }

    @Override
    public PotrosnjaKategorije potrosnja() {
        return new PotrosnjaKategorije(kategorijaId(), naziv(), direktno(), List.of());
    }
}