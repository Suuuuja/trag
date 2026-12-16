# SK8: Izveštaji (pregled potrošnje po kategorijama)

**Akter:** korisnik
**Preduslov:** korisnik ima kategorije troška.

## Osnovni scenario
1. Korisnik bira period (od, do).
2. Sistem prikazuje stablo kategorija troška; uz svaku kategoriju piše zbir troškova u periodu, uključujući sve njene podkategorije.

## Alternativni tokovi
- 2a. Datum "od" je posle datuma "do". Sistem prikazuje poruku i ne prikazuje izveštaj.

## Sistemski dijagram sekvenci

```mermaid
sequenceDiagram
    actor Korisnik
    participant Sistem
    Korisnik->>Sistem: VratiPotrosnjuPoKategorijama(od, do)
    Sistem-->>Korisnik: stablo kategorija sa zbirovima
```
