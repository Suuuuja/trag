# Ugovor UG13: VratiKoverte

**Operacija:** VratiKoverte(korisnikId): koverte i neraspoređeni novac
**Veza sa SK:** SK7 Koverte (osnovni scenario, tok 2a)

**Preduslovi:**
1. Korisnik je zadat.

**Postuslovi:**
1. Svaka glavna kategorija troška korisnika ima tačno jednu kovertu, a korisnik ima tačno jednu kovertu Štednja; koverte koje su nedostajale napravljene su sa stanjem 0.
2. Vraćene su sve koverte korisnika i samo one.
3. Neraspoređeni novac jednak je zbiru stanja novčanika korisnika umanjenom za zbir stanja njegovih koverti.
