package rs.trag.transakcije.potrosnja;

import java.math.BigDecimal;
import rs.trag.transakcije.paterni.Patern;

@Patern(naziv = "Composite", uloga = "Component", instanca = "potrosnja-po-kategorijama")
public abstract class CvorKategorije {

    private final Long kategorijaId;
    private final String naziv;
    private final BigDecimal direktno;

    protected CvorKategorije(Long kategorijaId, String naziv, BigDecimal direktno) {
        this.kategorijaId = kategorijaId;
        this.naziv = naziv;
        this.direktno = direktno;
    }

    public abstract PotrosnjaKategorije potrosnja();

    protected Long kategorijaId() {
        return kategorijaId;
    }

    protected String naziv() {
        return naziv;
    }

    protected BigDecimal direktno() {
        return direktno;
    }
}