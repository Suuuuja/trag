package rs.trag.transakcije.obavestenja;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KonfiguracijaPosmatraca {

    @Bean
    public ObjavljivacTransakcija objavljivacTransakcija(PosmatracKoverti koverte,
                                                         PosmatracUpozorenja upozorenja) {
        ObjavljivacTransakcija objavljivac = new ObjavljivacTransakcija();
        objavljivac.prijavi(koverte);
        objavljivac.prijavi(upozorenja);
        return objavljivac;
    }
}
