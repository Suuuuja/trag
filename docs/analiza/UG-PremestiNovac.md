# Ugovor UG15: PremestiNovac

**Operacija:** PremestiNovac(korisnikId, izKoverte, uKovertu, iznos): koverte i neraspoređeni novac
**Veza sa SK:** SK7 Koverte (alternativni tok 3a)

**Preduslovi:**
1. Korisnik, obe koverte i iznos su zadati.
2. Iznos je veći od nule.
3. Koverte su različite, postoje i pripadaju korisniku.
4. Iznos nije veći od stanja izvorne koverte.

**Postuslovi:**
1. Stanje izvorne koverte umanjeno je za iznos, a stanje odredišne uvećano za iznos.
2. Neraspoređeni novac nije promenjen.
