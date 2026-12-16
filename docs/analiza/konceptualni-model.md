# Konceptualni model (iteracija 2)

```mermaid
classDiagram
    class Novcanik {
        id
        korisnikId
        naziv
        tip
        stanje
    }
    class Kategorija {
        id
        korisnikId
        naziv
        vrsta
    }
    class Transakcija {
        id
        korisnikId
        vrsta
        iznos
        datum
        opis
    }
    Kategorija "*" --> "0..1" Kategorija : nadkategorija
    Transakcija "*" --> "1" Novcanik
    Transakcija "*" --> "1" Kategorija
```

- vrsta kategorije i vrsta transakcije: PRIHOD ili TROSAK
- podkategorija je uvek iste vrste kao nadkategorija
- stanje novčanika menjaju samo transakcije
