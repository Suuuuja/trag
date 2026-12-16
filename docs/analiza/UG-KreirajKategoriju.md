# Ugovor UG6: KreirajKategoriju

**Operacija:** KreirajKategoriju(korisnikId, naziv, vrsta, nadkategorijaId): signal
**Veza sa SK:** SK10 Upravljanje kategorijama

**Preduslovi:**
1. Korisnik je zadat.
2. Naziv je unet i ima najviše 50 znakova.
3. Ako nadkategorija nije zadata, vrsta je zadata.
4. Ako je nadkategorija zadata, ona postoji i pripada korisniku.
5. Korisnik pod istom nadkategorijom nema kategoriju sa istim nazivom.

**Postuslovi:**
1. Kategorija je zapamćena, dobila je identifikator i pripada korisniku.
2. Ako je nadkategorija zadata, kategorija je njena podkategorija i iste je vrste kao ona.
