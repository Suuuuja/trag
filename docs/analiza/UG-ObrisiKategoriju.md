# Ugovor UG12: ObrisiKategoriju

**Operacija:** ObrisiKategoriju(korisnikId, kategorijaId): signal
**Veza sa SK:** SK10 Upravljanje kategorijama (alternativni tok 3c), SK7 Koverte

**Preduslovi:**
1. Korisnik i kategorija su zadati.
2. Kategorija postoji i pripada korisniku.
3. Kategorija nema podkategorije.
4. Na kategoriju nije upisana nijedna transakcija.

**Postuslovi:**
1. Kategorija više ne postoji.
2. Ako je obrisana glavna kategorija troška, obrisana je i njena koverta, a njen novac postao je neraspoređen.
