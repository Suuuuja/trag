# SK10: Upravljanje kategorijama

**Akter:** korisnik
**Preduslov:** korisnik je poznat sistemu.

## Osnovni scenario
1. Korisnik otvara pregled kategorija.
2. Sistem prikazuje kategorije i njihove podkategorije, posebno za troškove i posebno za prihode.
3. Korisnik dodaje novu kategoriju: unosi naziv i bira kategoriju pod koju pripada.
4. Sistem pamti kategoriju i prikazuje je na izabranom mestu.

## Alternativni tokovi
- 2a. Korisnik prvi put otvara pregled. Sistem kreira početni skup kategorija i prikazuje ga.
- 3a. Korisnik dodaje novu glavnu kategoriju: unosi naziv i bira da li je kategorija troška ili prihoda.
- 4a. Na izabranom mestu već postoji kategorija sa tim nazivom. Sistem prikazuje poruku i ne dodaje kategoriju.

## Sistemski dijagram sekvenci

```mermaid
sequenceDiagram
    actor Korisnik
    participant Sistem
    Korisnik->>Sistem: VratiKategorije()
    Sistem-->>Korisnik: lista kategorija
    Korisnik->>Sistem: KreirajKategoriju(naziv, vrsta, nadkategorija)
    Sistem-->>Korisnik: signal
```
