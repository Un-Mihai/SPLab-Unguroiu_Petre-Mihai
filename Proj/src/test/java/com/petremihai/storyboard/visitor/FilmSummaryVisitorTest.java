package com.petremihai.storyboard.visitor;

import com.petremihai.storyboard.model.*;
import com.petremihai.storyboard.strategy.ContingencyCostStrategy;
import com.petremihai.storyboard.strategy.RawCostStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FilmSummaryVisitorTest {

    private Film sampleFilm() {
        Film film = new Film("Test", "Regizor", "Drama");
        Scene s1 = new Scene("S1", "Exterior");
        Shot a = new Shot("A", "WIDE");
        a.add(new ShotDuration(20));
        a.add(new BudgetItem("Lumini", new BigDecimal("1000")));
        a.add(new StoryboardImage("http://img/a.png", "schita"));
        Shot b = new Shot("B", "CLOSE_UP");
        b.add(new ScriptLine("Ana", "Salut"));
        b.add(new ScriptLine("Ion", "Buna"));
        b.add(new ScriptLine("Ana", "Ce faci?"));
        b.add(new ShotDuration(45));
        s1.add(a);
        s1.add(b);
        Scene s2 = new Scene("S2", "Interior");
        Shot c = new Shot("C", "MEDIUM");
        c.add(new BudgetItem("Decor", new BigDecimal("500")));
        c.add(new ShotDuration(60));
        s2.add(c);
        film.add(s1);
        film.add(s2);
        return film;
    }

    @Test
    void computesTotalsWithRawStrategy() {
        FilmSummaryVisitor visitor = new FilmSummaryVisitor(new RawCostStrategy());
        sampleFilm().accept(visitor);
        FilmSummary summary = visitor.getSummary();

        assertEquals(2, summary.sceneCount());
        assertEquals(3, summary.shotCount());
        assertEquals(3, summary.scriptLineCount());
        assertEquals(1, summary.imageCount());
        assertEquals(125, summary.totalSeconds());
        assertEquals("2:05", summary.totalDuration());
        assertEquals(new BigDecimal("1500.00"), summary.totalBudget());
        assertEquals(List.of("Ana", "Ion"), summary.characters());

        assertEquals(65, summary.scenes().get(0).seconds());
        assertEquals(new BigDecimal("1000.00"), summary.scenes().get(0).budget());
        assertEquals(new BigDecimal("500.00"), summary.scenes().get(1).budget());
    }

    @Test
    void contingencyStrategyAddsTenPercent() {
        FilmSummaryVisitor visitor = new FilmSummaryVisitor(new ContingencyCostStrategy());
        sampleFilm().accept(visitor);
        FilmSummary summary = visitor.getSummary();

        assertEquals(0, new BigDecimal("1500").compareTo(summary.rawBudget()));
        assertEquals(new BigDecimal("1650.00"), summary.totalBudget());
        assertEquals(new BigDecimal("1100.00"), summary.scenes().get(0).budget());
        assertEquals("contingency", summary.costStrategy());
    }

    @Test
    void emptyFilmHasZeroTotals() {
        FilmSummaryVisitor visitor = new FilmSummaryVisitor(new RawCostStrategy());
        new Film("Gol", null, null).accept(visitor);
        FilmSummary summary = visitor.getSummary();

        assertEquals(0, summary.sceneCount());
        assertEquals("0:00", summary.totalDuration());
        assertEquals(new BigDecimal("0.00"), summary.totalBudget());
    }
}
