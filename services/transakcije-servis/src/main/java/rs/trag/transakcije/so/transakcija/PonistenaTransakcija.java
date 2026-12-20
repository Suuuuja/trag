package rs.trag.transakcije.so.transakcija;

import java.math.BigDecimal;
import rs.trag.transakcije.domen.VrstaTransakcije;

public record PonistenaTransakcija(Long transakcijaId, VrstaTransakcije vrsta, BigDecimal iznos,
                                   BigDecimal stanjePre, BigDecimal stanjePosle) {
}