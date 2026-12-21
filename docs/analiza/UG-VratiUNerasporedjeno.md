# Ugovor UG17: VratiUNerasporedjeno

**Operacija:** VratiUNerasporedjeno(korisnikId, koverta, iznos): koverte i neraspoređeni novac
**Veza sa SK:** SK7 Koverte (alternativni tok 3b)

**Preduslovi:**
1. Korisnik, koverta i iznos su zadati.
2. Iznos je veći od nule.
3. Koverta postoji i pripada korisniku.
4. Iznos nije veći od stanja koverte.

**Postuslovi:**
1. Stanje koverte umanjeno je za iznos; ostale koverte nisu promenjene.
2. Neraspoređeni novac uvećan je za iznos.

**Napomena:** Dodato 21.12.2026. posle isprobavanja: bez ove operacije korisnik nije mogao da poništi raspodelu.
