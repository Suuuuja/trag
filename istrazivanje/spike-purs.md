# Spike: preuzimanje stavki fiskalnog računa sa portala PURS (iteracija 3)

**Svrha:** smanjiti rizik iteracije 4 (SK3, skeniranje računa) pre nego što se napiše ijedan ugovor. Spike je kratka, vremenski ograničena proba. Kod iz spike-a ne ulazi u aplikaciju; ulazi samo ono što smo saznali.

**Vremensko ograničenje:** najviše 2 sata.

## Pitanja na koja spike odgovara

1. Da li se za link sa QR koda (`https://suf.purs.gov.rs/v/?vl=...`) mogu dobiti stavke računa kao JSON, slanjem istog linka sa zaglavljem `Accept: application/json`?
2. Koja polja stižu: prodavnica i PIB, vreme, ukupan iznos, stavke (naziv, količina, jedinica, jedinična cena, ukupno), PDV, način plaćanja?
3. Šta od toga može da se pročita iz samog `vl` parametra bez interneta (ukupan iznos, vreme, broj računa)?
4. Šta se dešava kada portal ne odgovori, kada je račun nepoznat ili kada je link izmenjen?
5. Da li je portal dovoljno brz i stabilan da se poziva odmah, ili poziv treba da ide u pozadini (kandidat za State i Kafka iz plana)?

## Šta je poznato pre spike-a (21.12.2026.)

Više otvorenih projekata radi isto. Jedan opisuje da dekodira `vl` bez interneta (iznos, datum, broj računa), a zatim isti link traži sa `Accept: application/json` i dobija prodavnicu, stavke sa količinom i jedinicom, PDV i plaćanja. Drugi dodaje da kao rezervu čita odštampani tekst računa (journal) kada strukturisani podaci nedostaju. Tačna struktura odgovora nije potvrđena; to je prvi zadatak spike-a.

Izvori: github.com/b4blue/receipt-tracker, github.com/turanjanin/serbian-fiscal-receipts-parser, github.com/nscepanovic/hostly (pregledano 21.12.2026.).

## Koraci

1. Aleks skenira QR kod sa 2 do 3 stvarna računa (različite prodavnice) i sačuva linkove.
2. Mali Java program van aplikacije (`istrazivanje/spike-purs/`) pošalje GET na link sa `Accept: application/json` i sačuva ceo odgovor u fajl.
3. Iz odgovora zapisati koja polja postoje i kako izgleda jedna stavka.
4. Probati i bez zaglavlja (HTML) i sa izmenjenim linkom, i zapisati šta stiže.
5. Zapisati odgovore na pitanja 1 do 5 u ovaj fajl i jedan red u dnevnik.

## Odluka posle spike-a

- Ako JSON sa stavkama stiže pouzdano: SK3 ide u iteraciju 4 kako je planirano, uz Abstract Factory za porodicu „fiskalni sistem Srbije” (kasnije Crna Gora).
- Ako ne stiže ili je nestabilno: SK3 koristi čitanje odštampanog teksta kao rezervu, a poziv ide u pozadinu.

## Napomena

Portal je javan i namenjen proveri računa od strane kupca. Spike šalje mali broj zahteva, samo za Aleksine sopstvene račune.
