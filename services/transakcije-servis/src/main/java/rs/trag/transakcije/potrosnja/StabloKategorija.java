package rs.trag.transakcije.potrosnja;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class StabloKategorija {

    private StabloKategorija() {
    }

    public static List<CvorKategorije> izgradi(List<OpisKategorije> kategorije,
                                               Map<Long, BigDecimal> direktniZbirovi) {
        List<OpisKategorije> poredane = new ArrayList<>(kategorije);
        poredane.sort(Comparator.comparing(OpisKategorije::naziv));

        Map<Long, List<OpisKategorije>> decaPoRoditelju = new HashMap<>();
        List<OpisKategorije> koreni = new ArrayList<>();
        for (OpisKategorije opis : poredane) {
            if (opis.nadkategorijaId() == null) {
                koreni.add(opis);
            } else {
                decaPoRoditelju.computeIfAbsent(opis.nadkategorijaId(), k -> new ArrayList<>()).add(opis);
            }
        }

        List<CvorKategorije> stablo = new ArrayList<>();
        for (OpisKategorije koren : koreni) {
            stablo.add(napravi(koren, decaPoRoditelju, direktniZbirovi));
        }
        return stablo;
    }

    private static CvorKategorije napravi(OpisKategorije opis,
                                          Map<Long, List<OpisKategorije>> decaPoRoditelju,
                                          Map<Long, BigDecimal> direktniZbirovi) {
        BigDecimal direktno = direktniZbirovi.getOrDefault(opis.id(), BigDecimal.ZERO);
        List<OpisKategorije> deca = decaPoRoditelju.getOrDefault(opis.id(), List.of());
        if (deca.isEmpty()) {
            return new ListKategorije(opis.id(), opis.naziv(), direktno);
        }
        GrupaKategorija grupa = new GrupaKategorija(opis.id(), opis.naziv(), direktno);
        for (OpisKategorije dete : deca) {
            grupa.dodaj(napravi(dete, decaPoRoditelju, direktniZbirovi));
        }
        return grupa;
    }
}