# Ugovor UG10: VratiPotrosnjuPoKategorijama

**Operacija:** VratiPotrosnjuPoKategorijama(korisnikId, od, do): stablo kategorija sa zbirovima
**Veza sa SK:** SK8 Izveštaji (pregled potrošnje po kategorijama)

**Preduslovi:**
1. Korisnik i period su zadati.
2. Datum "od" nije posle datuma "do".

**Postuslovi:**
1. Zbir svake kategorije jednak je zbiru njenih direktnih troškova u periodu i zbirova njenih podkategorija.
2. Zbir svih korenskih kategorija jednak je ukupnim troškovima korisnika u periodu.
