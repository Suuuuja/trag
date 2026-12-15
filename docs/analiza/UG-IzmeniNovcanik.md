# Ugovor UG2: IzmeniNovcanik

**Operacija:** IzmeniNovcanik(novcanikId, korisnikId, naziv, tip): signal
**Veza sa SK:** SK2 Upravljanje novčanicima, izmena novčanika

**Preduslovi:**
1. Novčanik i korisnik su zadati.
2. Naziv novčanika je unet i ima najviše 50 znakova.
3. Tip novčanika je zadat.
4. Novčanik postoji i pripada korisniku.
5. Korisnik nema drugi novčanik sa istim nazivom.

**Postuslovi:**
1. Naziv i tip novčanika jednaki su zadatim.
2. Novčanik i dalje pripada istom korisniku.
3. Stanje novčanika je nepromenjeno.