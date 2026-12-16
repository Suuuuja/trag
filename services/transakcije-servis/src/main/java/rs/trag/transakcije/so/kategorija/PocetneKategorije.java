package rs.trag.transakcije.so.kategorija;

import java.util.List;

final class PocetneKategorije {

    record Grana(String naziv, List<String> podkategorije) {
    }

    static final List<Grana> TROSKOVI = List.of(
            new Grana("Hrana", List.of("Namirnice", "Restorani i kafići", "Dostava hrane", "Pekara i brza hrana")),
            new Grana("Stanovanje", List.of("Kirija", "Režije", "Internet i telefon", "Održavanje stana")),
            new Grana("Prevoz", List.of("Gradski prevoz", "Gorivo", "Taksi", "Međugradski prevoz", "Održavanje vozila")),
            new Grana("Zdravlje", List.of("Apoteka", "Lekari", "Stomatolog")),
            new Grana("Lična nega", List.of("Kozmetika", "Frizer")),
            new Grana("Odeća i obuća", List.of("Odeća", "Obuća")),
            new Grana("Obrazovanje", List.of("Knjige i literatura", "Kursevi", "Školarina i ispiti")),
            new Grana("Zabava i slobodno vreme",
                    List.of("Izlasci", "Bioskop i pozorište", "Sport i rekreacija", "Hobiji", "Putovanja")),
            new Grana("Pretplate", List.of("Streaming", "Aplikacije i softver")),
            new Grana("Kućni ljubimci", List.of("Hrana za ljubimce", "Veterinar")),
            new Grana("Pokloni i donacije", List.of("Pokloni", "Donacije")),
            new Grana("Finansije", List.of("Bankarske provizije", "Osiguranje")),
            new Grana("Ostalo", List.of()));

    static final List<String> PRIHODI = List.of(
            "Plata", "Stipendija", "Od porodice", "Honorar",
            "Primljeni pokloni", "Povraćaj novca", "Prodaja stvari", "Ostali prihodi");

    private PocetneKategorije() {
    }

    static int ukupnoKategorija() {
        int ukupno = PRIHODI.size();
        for (Grana grana : TROSKOVI) {
            ukupno += 1 + grana.podkategorije().size();
        }
        return ukupno;
    }
}