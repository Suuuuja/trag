# Ugovor UG9: ObrisiTransakciju

**Operacija:** ObrisiTransakciju(korisnikId, transakcijaId): signal
**Veza sa SK:** SK4 Ručni unos troška (alternativni tok 4c), SK11 Ručni unos prihoda (alternativni tok 4b), SK7 Koverte

**Preduslovi:**
1. Korisnik i transakcija su zadati.
2. Transakcija postoji i pripada korisniku.
3. Ako je transakcija prihod, stanje novčanika nije manje od iznosa prihoda.

**Postuslovi:**
1. Transakcija više ne postoji.
2. Ako je obrisan trošak, stanje novčanika je uvećano za iznos; ako je obrisan prihod, umanjeno za iznos.
3. Ako je obrisan trošak, koverta glavne kategorije troška uvećana je za iznos.
4. Ako je obrisan prihod i neraspoređeni novac je zbog toga postao negativan, korisnik je dobio upozorenje da je rasporedio više novca nego što ima.
