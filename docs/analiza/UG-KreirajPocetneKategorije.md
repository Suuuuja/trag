# Ugovor UG5: KreirajPocetneKategorije

**Operacija:** KreirajPocetneKategorije(korisnikId): signal
**Veza sa SK:** SK10 Upravljanje kategorijama, alternativni tok 2a

**Preduslovi:**
1. Korisnik je zadat.
2. Korisnik nema nijednu kategoriju.

**Postuslovi:**
1. Korisnik ima sve kategorije iz početnog skupa.
2. Svaka podkategorija je iste vrste kao njena nadkategorija.

**Početni skup:**
- Troškovi: Hrana (Namirnice, Restorani i kafići), Prevoz (Gorivo, Gradski prevoz), Stanovanje (Kirija, Režije), Zdravlje, Odeća, Zabava, Obrazovanje, Ostalo
- Prihodi: Plata, Stipendija, Od porodice, Honorar, Ostali prihodi
