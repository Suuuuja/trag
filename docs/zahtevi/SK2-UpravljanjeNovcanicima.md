# SK2: Upravljanje novčanicima

**Akter:** korisnik
**Preduslov:** korisnik je poznat sistemu.

## Osnovni scenario
1. Korisnik otvara pregled novčanika.
2. Sistem prikazuje novčanike korisnika (naziv, tip, stanje), poređane po nazivu.
3. Korisnik dodaje novi novčanik: unosi naziv, bira tip (gotovina, tekući račun, kartica) i unosi početno stanje.
4. Sistem pamti novčanik i prikazuje ga u pregledu.

## Alternativni tokovi
- 3a. Korisnik menja postojeći novčanik: unosi novi naziv ili bira drugi tip. Sistem pamti izmenu; stanje ostaje isto.
- 3b. Korisnik briše novčanik. Sistem ga briše i uklanja iz pregleda.
  - 3b1. Novčanik ima novca. Sistem prikazuje poruku i ne briše novčanik.
  - 3b2. U novčaniku postoje unete transakcije. Sistem prikazuje poruku i ne briše novčanik, da se ne izgubi trag novca.
- 4a. Korisnik već ima novčanik sa tim nazivom. Sistem prikazuje poruku i ne pamti novčanik.
- 4b. Početno stanje je negativno. Sistem prikazuje poruku i ne pamti novčanik.

## Sistemski dijagram sekvenci

```mermaid
sequenceDiagram
    actor Korisnik
    participant Sistem
    Korisnik->>Sistem: VratiNovcanikeKorisnika()
    Sistem-->>Korisnik: lista novčanika
    Korisnik->>Sistem: KreirajNovcanik(naziv, tip, pocetnoStanje)
    Sistem-->>Korisnik: novčanik
    Korisnik->>Sistem: IzmeniNovcanik(novcanik, naziv, tip)
    Sistem-->>Korisnik: novčanik
    Korisnik->>Sistem: ObrisiNovcanik(novcanik)
    Sistem-->>Korisnik: signal
```
