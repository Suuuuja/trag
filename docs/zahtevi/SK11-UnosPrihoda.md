# SK11: Ručni unos prihoda

**Akter:** korisnik
**Preduslov:** korisnik ima bar jedan novčanik.

## Osnovni scenario
1. Korisnik bira da unese prihod.
2. Sistem prikazuje novčanike korisnika i kategorije prihoda.
3. Korisnik unosi iznos, datum i opis, i bira novčanik i kategoriju.
4. Sistem pamti prihod, uvećava stanje novčanika i prikazuje prihod i novo stanje.

## Alternativni tokovi
- 4a. Iznos nije veći od nule ili je datum u budućnosti. Sistem prikazuje poruku i ne pamti prihod.
- 4b. Korisnik primećuje grešku i briše upravo uneti prihod. Sistem briše prihod i umanjuje stanje novčanika za njegov iznos.
  - 4b1. U novčaniku više nema toliko novca (potrošen je u međuvremenu). Sistem prikazuje poruku i ne briše prihod.

## Sistemski dijagram sekvenci

```mermaid
sequenceDiagram
    actor Korisnik
    participant Sistem
    Korisnik->>Sistem: VratiNovcanikeKorisnika()
    Sistem-->>Korisnik: lista novčanika
    Korisnik->>Sistem: VratiKategorije()
    Sistem-->>Korisnik: lista kategorija
    Korisnik->>Sistem: UnesiTransakciju(PRIHOD, iznos, datum, opis, novcanik, kategorija)
    Sistem-->>Korisnik: prihod i novo stanje novčanika
    Korisnik->>Sistem: ObrisiTransakciju(prihod)
    Sistem-->>Korisnik: signal
```
