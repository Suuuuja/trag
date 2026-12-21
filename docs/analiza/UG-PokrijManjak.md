# Ugovor UG18: PokrijManjak

**Operacija:** PokrijManjak(korisnikId, koverta): koverte i neraspoređeni novac
**Veza sa SK:** SK7 Koverte (alternativni tok 3c)

**Preduslovi:**
1. Korisnik i koverta su zadati.
2. Koverta postoji i pripada korisniku.
3. Koverta je u minusu.
4. Bar jedna druga koverta ima slobodnog novca.

**Postuslovi:**
1. Koverta je uvećana za novac uzet iz drugih koverti, po predlogu: prvo iz koverti sa najviše novca, Štednja poslednja, dok se manjak ne pokrije ili dok ima novca.
2. Nijedna druga koverta nije uvećana.
3. Zbir svih koverti i neraspoređeni novac nisu promenjeni.

**Napomena:** Dodato 21.12.2026. po načelu korisnice: aplikacija predlaže, korisnik potvrđuje. Predlog se računa u trenutku potvrde, pa uvek odgovara trenutnom stanju koverti.
