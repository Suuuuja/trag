package rs.trag.transakcije.so;

import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.paterni.Patern;

@Patern(naziv = "TemplateMethod", uloga = "AbstractClass", instanca = "sistemske-operacije")
public abstract class OpstaSistemskaOperacija<U, R> {

    private final TransactionTemplate transakcija;

    protected OpstaSistemskaOperacija(TransactionTemplate transakcija) {
        this.transakcija = transakcija;
    }

    public final R izvrsi(U ulaz) {
        return transakcija.execute(status -> {
            proveriPreduslove(ulaz);
            R rezultat = izvrsiOperaciju(ulaz);
            proveriPostuslove(ulaz, rezultat);
            return rezultat;
        });
    }

    protected abstract void proveriPreduslove(U ulaz);

    protected abstract R izvrsiOperaciju(U ulaz);

    protected abstract void proveriPostuslove(U ulaz, R rezultat);

    protected void zahtevaj(boolean uslov, String poruka) {
        if (!uslov) {
            throw new PrekrsenUgovorException(poruka);
        }
    }
}