# Ugovor UG8: UnesiTransakciju

**Operacija:** UnesiTransakciju(korisnikId, vrsta, iznos, datum, opis, novcanikId, kategorijaId): transakcija
**Veza sa SK:** SK4 Ručni unos troška, SK11 Ručni unos prihoda, SK7 Koverte

**Preduslovi:**
1. Korisnik, vrsta i datum su zadati.
2. Iznos je veći od nule.
3. Datum nije u budućnosti.
4. Opis ima najviše 200 znakova.
5. Novčanik postoji i pripada korisniku.
6. Kategorija postoji, pripada korisniku i iste je vrste kao transakcija.
7. Ako je transakcija trošak, iznos nije veći od stanja novčanika.

**Postuslovi:**
1. Transakcija je zapamćena i dobila je identifikator.
2. Ako je transakcija trošak, stanje novčanika je umanjeno za iznos; ako je prihod, uvećano za iznos.
3. Stanje novčanika nije negativno.
4. Ako je transakcija trošak, koverta glavne kategorije troška umanjena je najpre za deo iznosa koji pokriva njeno stanje; preostali deo automatski je pokriven iz neraspoređenog novca, a deo koji ni on ne pokriva dodatno umanjuje kovertu, pa ona odlazi u minus.
5. Ako je koverta otišla u minus, korisnik je dobio upozorenje sa predlogom pokrivanja: druge koverte, prvo one sa najviše novca, a Štednja poslednja. Upozorenje nosi kovertu na koju se odnosi.
6. Druge koverte, uključujući Štednju, nisu promenjene. Iz njih se novac uzima tek kada korisnik potvrdi predlog (UG18).

**Napomena:** Postuslove 4 do 6 ostvaruju posmatrači (patern Observer) koje sistemska operacija obaveštava posle upisa, u istoj transakciji baze. Načelo od 21.12.2026: aplikacija predlaže, korisnik potvrđuje; automatski se koristi samo neraspoređeni novac, jer on još nije ničemu namenjen.
