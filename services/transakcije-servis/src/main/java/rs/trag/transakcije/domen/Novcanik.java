package rs.trag.transakcije.domen;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "novcanik")
public class Novcanik {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String naziv;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipNovcanika tip;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal stanje;

    protected Novcanik() {
    }

    public Novcanik(String naziv, TipNovcanika tip, BigDecimal stanje) {
        this.naziv = naziv;
        this.tip = tip;
        this.stanje = stanje;
    }

    public Long getId() {
        return id;
    }

    public String getNaziv() {
        return naziv;
    }

    public TipNovcanika getTip() {
        return tip;
    }

    public BigDecimal getStanje() {
        return stanje;
    }
}
