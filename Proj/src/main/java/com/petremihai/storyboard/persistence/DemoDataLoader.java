package com.petremihai.storyboard.persistence;

import com.petremihai.storyboard.model.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

// Introduce un film exemplu daca baza de date este goala
@Component
@Profile("!test")
public class DemoDataLoader implements CommandLineRunner {
    private final CrudRepository<Film, Long> films;

    public DemoDataLoader(CrudRepository<Film, Long> films) {
        this.films = films;
    }

    @Override
    public void run(String... args) {
        if (!films.findAll().isEmpty()) {
            return;
        }

        Film film = new Film("Ultimul tren", "Ana Popescu", "Drama");

        Scene station = new Scene("Gara noaptea", "Exterior - Gara de Nord");
        Shot wide = new Shot("Peronul gol", "WIDE");
        wide.add(new StoryboardImage("https://picsum.photos/seed/peron/640/360", "Peron in ceata, lumini galbene"));
        wide.add(new ShotDuration(20));
        wide.add(new BudgetItem("Lumini + generator", new BigDecimal("1500")));
        Shot close = new Shot("Ana ajunge prea tarziu", "CLOSE_UP");
        close.add(new ScriptLine("Ana", "Am pierdut trenul?"));
        close.add(new ScriptLine("Paznicul", "Ultimul a plecat acum cinci minute."));
        close.add(new ShotDuration(8));
        close.add(new BudgetItem("Actori (2 zile)", new BigDecimal("800")));
        station.add(wide);
        station.add(close);

        Scene wagon = new Scene("Vagonul de noapte", "Interior - studio");
        Shot tracking = new Shot("Calatorul misterios", "TRACKING");
        tracking.add(new StoryboardImage("https://picsum.photos/seed/vagon/640/360", "Culoar ingust, camera urmareste"));
        tracking.add(new ScriptLine("Strainul", "Si eu am pierdut ceva in noaptea asta."));
        tracking.add(new ShotDuration(35));
        tracking.add(new BudgetItem("Decor vagon", new BigDecimal("3200")));
        tracking.add(new BudgetItem("Dolly + sine", new BigDecimal("450")));
        wagon.add(tracking);

        film.add(station);
        film.add(wagon);
        films.save(film);
    }
}
