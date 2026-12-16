# SK4: Ručni unos troška

**Akter:** korisnik
**Preduslov:** korisnik ima bar jedan novčanik.

## Osnovni scenario
1. Korisnik bira da unese trošak.
2. Sistem prikazuje novčanike korisnika i kategorije troška.
3. Korisnik unosi iznos, datum i opis, i bira novčanik i kategoriju.
4. Sistem pamti trošak, umanjuje stanje novčanika i prikazuje trošak i novo stanje.

## Alternativni tokovi
- 4a. Iznos je veći od stanja novčanika. Sistem prikazuje poruku i ne pamti trošak.
- 4b. Iznos nije veći od nule ili je datum u budućnosti. Sistem prikazuje poruku i ne pamti trošak.
- 4c. Korisnik primećuje grešku i briše upravo uneti trošak. Sistem briše trošak i vraća iznos u novčanik.

## Sistemski dijagram sekvenci

```mermaid
sequenceDiagram
    actor Korisnik
    participant Sistem
    Korisnik->>Sistem: VratiNovcanikeKorisnika()
    Sistem-->>Korisnik: lista novčanika
    Korisnik->>Sistem: VratiKategorije()
    Sistem-->>Korisnik: lista kategorija
    Korisnik->>Sistem: UnesiTransakciju(TROSAK, iznos, datum, opis, novcanik, kategorija)
    Sistem-->>Korisnik: trošak i novo stanje novčanika
    Korisnik->>Sistem: ObrisiTransakciju(trosak)
    Sistem-->>Korisnik: signal
```
