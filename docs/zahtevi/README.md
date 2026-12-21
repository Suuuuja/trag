# Slučajevi korišćenja Traga

Broj je identifikator slučaja korišćenja, a ne redosled izrade. Redosled određuje plan iteracija (rizik, pokrivenost arhitekture, kritičnost, rano uvođenje paterna). Nov slučaj korišćenja dobija prvi slobodan broj; brojevi se ne menjaju.

| Broj | Slučaj korišćenja | Iteracija | Status |
|------|-------------------|-----------|--------|
| SK1 | Registracija i prijava | 5 | planiran |
| SK2 | Upravljanje novčanicima | 1 | završen |
| SK3 | Skeniranje fiskalnog računa | 4 (spike u 3) | planiran |
| SK4 | Ručni unos troška | 2 | završen |
| SK5 | Automatska kategorizacija stavki | kasnije | planiran |
| SK6 | Tabela troškova | 5 | planiran |
| SK7 | Koverte (raspodela novca po kategorijama) | 3 | u izradi |
| SK8 | Izveštaji i grafici | 2 (osnovni deo), 5 | osnovni deo završen |
| SK9 | Izvoz u Excel i CSV | 5 | planiran |
| SK10 | Upravljanje kategorijama | 2 | završen |
| SK11 | Ručni unos prihoda | 2 | završen |

Opis slučaja korišćenja piše se na početku iteracije u kojoj se slučaj radi.

SK7 je ranije glasio „Mesečni budžet po kategoriji”; 20.12.2026. preimenovan u koverte i pomeren u iteraciju 3 (videti dnevnik). Odluke od 21.12.2026: prihod najpre postaje neraspoređen, pa ga korisnik raspoređuje; koverte nemaju mesece; svaka glavna kategorija troška automatski ima kovertu.
