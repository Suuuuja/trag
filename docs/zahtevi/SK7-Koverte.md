# SK7: Koverte (raspodela novca po kategorijama)

**Akter:** korisnik
**Preduslov:** korisnik ima bar jedan novčanik.

## Osnovni scenario
1. Korisnik otvara pregled koverti.
2. Sistem prikazuje kovertu za svaku glavnu kategoriju troška, kovertu Štednja, stanje svake koverte i neraspoređeni novac.
3. Korisnik raspoređuje neraspoređeni novac: za jednu ili više koverti unosi iznos.
4. Sistem uvećava stanja izabranih koverti, umanjuje neraspoređeni novac i prikazuje nova stanja.

## Alternativni tokovi
- 1a. Korisnik otvara upozorenja. Sistem prikazuje upozorenja korisnika, od najnovijeg.
- 2a. Neka glavna kategorija troška nema kovertu (prvo otvaranje ili nova kategorija). Sistem pravi koverte koje nedostaju, sa stanjem 0; novac koji nije u kovertama je neraspoređen.
- 3a. Korisnik premešta novac iz jedne koverte u drugu: bira koverte i iznos. Sistem umanjuje izvornu kovertu, uvećava odredišnu i prikazuje nova stanja.
  - 3a1. U izvornoj koverti nema toliko novca. Sistem prikazuje poruku i ne premešta novac.
- 3b. Korisnik vraća novac iz koverte u neraspoređeno: bira kovertu i iznos. Sistem umanjuje kovertu, uvećava neraspoređeni novac i prikazuje nova stanja.
  - 3b1. U koverti nema toliko novca. Sistem prikazuje poruku i ne vraća novac.
- 3c. Korisnik potvrđuje predlog pokrivanja koverte koja je u minusu. Sistem uzima novac iz drugih koverti po predlogu (prvo one sa najviše novca, Štednja poslednja) i prikazuje nova stanja.
  - 3c1. Koverta nije u minusu ili nijedna druga koverta nema slobodnog novca. Sistem prikazuje poruku i ništa ne menja.
- 4a. Zbir unetih iznosa veći je od neraspoređenog novca. Sistem prikazuje poruku i ne raspoređuje novac.
- 4b. Neki od unetih iznosa nije veći od nule. Sistem prikazuje poruku i ne raspoređuje novac.

## Veza sa drugim slučajevima korišćenja
- Kada korisnik unese trošak (SK4), sistem ga skida sa koverte glavne kategorije troška. Ako u koverti nema dovoljno novca, razliku automatski pokriva iz neraspoređenog novca. Ako ni to nije dovoljno, koverta odlazi u minus, a korisnik dobija upozorenje sa predlogom pokrivanja iz drugih koverti (prvo one sa najviše novca, Štednja poslednja). Druge koverte se ne diraju dok korisnik ne potvrdi predlog.
- Kada korisnik unese prihod (SK11), novac postaje neraspoređen.
- Kada korisnik obriše trošak, iznos se vraća u kovertu glavne kategorije troška.
- Kada korisnik obriše glavnu kategoriju troška (SK10), briše se i njena koverta, a njen novac postaje neraspoređen.

## Pravilo
Zbir stanja svih koverti i neraspoređenog novca uvek je jednak zbiru stanja svih novčanika korisnika. Neraspoređeni novac se računa, ne pamti. Koverta nema mesece: ostatak ostaje u njoj.

## Sistemski dijagram sekvenci

```mermaid
sequenceDiagram
    actor Korisnik
    participant Sistem
    Korisnik->>Sistem: VratiKoverte()
    Sistem-->>Korisnik: koverte i neraspoređeni novac
    Korisnik->>Sistem: RasporediNovac(lista: koverta, iznos)
    Sistem-->>Korisnik: koverte i neraspoređeni novac
    Korisnik->>Sistem: PremestiNovac(izKoverte, uKovertu, iznos)
    Sistem-->>Korisnik: koverte i neraspoređeni novac
    Korisnik->>Sistem: VratiUNerasporedjeno(koverta, iznos)
    Sistem-->>Korisnik: koverte i neraspoređeni novac
    Korisnik->>Sistem: PokrijManjak(koverta)
    Sistem-->>Korisnik: koverte i neraspoređeni novac
    Korisnik->>Sistem: VratiUpozorenja()
    Sistem-->>Korisnik: lista upozorenja
```
