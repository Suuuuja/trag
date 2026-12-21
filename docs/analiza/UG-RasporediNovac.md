# Ugovor UG14: RasporediNovac

**Operacija:** RasporediNovac(korisnikId, lista parova koverta i iznos): koverte i neraspoređeni novac
**Veza sa SK:** SK7 Koverte (koraci 3 i 4)

**Preduslovi:**
1. Korisnik je zadat i lista nije prazna.
2. Svaki iznos je veći od nule.
3. Svaka koverta postoji, pripada korisniku i u listi se pojavljuje najviše jednom.
4. Zbir iznosa nije veći od neraspoređenog novca.

**Postuslovi:**
1. Stanje svake izabrane koverte uvećano je za njen iznos; ostale koverte nisu promenjene.
2. Neraspoređeni novac umanjen je za zbir iznosa.
