# Ugovor UG8: UnesiTransakciju

**Operacija:** UnesiTransakciju(korisnikId, vrsta, iznos, datum, opis, novcanikId, kategorijaId): transakcija
**Veza sa SK:** SK4 Ručni unos troška, SK11 Ručni unos prihoda

**Preduslovi:**
1. Korisnik, vrsta i datum su zadati.
2. Iznos je veći od nule.
3. Datum nije u budućnosti.
4. Opis ima najviše 200 znakova.
5. Novčanik postoji i pripada korisniku.
6. Kategorija postoji, pripada korisniku i iste je vrste kao transakcija.
7. Ako je transakcija trošak, iznos nije veći od stanja novčanika.

**Postuslovi:**
1. Transakcija je zapamćena i dobila je identifikator.
2. Ako je transakcija trošak, stanje novčanika je umanjeno za iznos; ako je prihod, uvećano za iznos.
3. Stanje novčanika nije negativno.
