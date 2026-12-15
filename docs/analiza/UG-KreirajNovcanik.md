# Ugovor UG1: KreirajNovcanik

**Operacija:** KreirajNovcanik(korisnikId, naziv, tip, pocetnoStanje): signal
**Veza sa SK:** SK2 Upravljanje novčanicima, kreiranje novčanika

**Preduslovi:**
1. Korisnik je zadat.
2. Naziv novčanika je unet i ima najviše 50 znakova.
3. Tip novčanika je zadat.
4. Početno stanje nije negativno.
5. Korisnik nema novčanik sa istim nazivom.

**Postuslovi:**
1. Novčanik je zapamćen i dobio je identifikator.
2. Novčanik pripada korisniku koji ga je kreirao.
3. Stanje zapamćenog novčanika jednako je zadatom početnom stanju.