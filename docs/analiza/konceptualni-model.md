# Konceptualni model (iteracija 3)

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
    class Koverta {
        id
        korisnikId
        stanje
        stednja
    }
    class Upozorenje {
        id
        korisnikId
        poruka
        vreme
    }
    Kategorija "*" --> "0..1" Kategorija : nadkategorija
    Transakcija "*" --> "1" Novcanik
    Transakcija "*" --> "1" Kategorija
    Koverta "0..1" --> "0..1" Kategorija : glavna kategorija troška
```

- vrsta kategorije i vrsta transakcije: PRIHOD ili TROSAK
- podkategorija je uvek iste vrste kao nadkategorija
- stanje novčanika menjaju samo transakcije
- koverta Štednja nema kategoriju; svaka druga koverta pripada tačno jednoj glavnoj kategoriji troška
- stanje koverte može biti negativno (prekoračenje)
- neraspoređeni novac nije atribut: računa se kao zbir stanja novčanika umanjen za zbir stanja koverti
