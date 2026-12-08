package com.petremihai.storyboard.visitor;

import com.petremihai.storyboard.model.*;
import com.petremihai.storyboard.strategy.CostStrategy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// Visitor care parcurge tot arborele si calculeaza rezumatul filmului
// (echivalentul BookStatistics din book project). Bugetul final este
// calculat cu strategia primita (Strategy).
public class FilmSummaryVisitor implements Visitor {
    private final CostStrategy costStrategy;

    private Film film;
    private int shotCount, scriptLineCount, imageCount, totalSeconds;
    private BigDecimal rawBudget = BigDecimal.ZERO;
    private final Set<String> characters = new LinkedHashSet<>();
    private final List<FilmSummary.SceneSummary> scenes = new ArrayList<>();

    // acumulatori pentru scena curenta
    private int sceneShots, sceneSeconds;
    private BigDecimal sceneBudget;

    public FilmSummaryVisitor(CostStrategy costStrategy) {
        this.costStrategy = costStrategy;
    }

    public FilmSummary getSummary() {
        return new FilmSummary(
                film != null ? film.getId() : null,
                film != null ? film.getTitle() : null,
                scenes.size(), shotCount, scriptLineCount, imageCount,
                totalSeconds, FilmSummary.formatDuration(totalSeconds),
                rawBudget, costStrategy.apply(rawBudget), costStrategy.getName(),
                List.copyOf(characters), List.copyOf(scenes));
    }

    @Override
    public void visit(Film film) { this.film = film; }

    @Override
    public void visit(Scene scene) {
        sceneShots = 0;
        sceneSeconds = 0;
        sceneBudget = BigDecimal.ZERO;
    }

    @Override
    public void leave(Scene scene) {
        scenes.add(new FilmSummary.SceneSummary(scene.getId(), scene.getTitle(), sceneShots,
                sceneSeconds, FilmSummary.formatDuration(sceneSeconds), costStrategy.apply(sceneBudget)));
    }

    @Override
    public void visit(Shot shot) {
        shotCount++;
        sceneShots++;
    }

    @Override
    public void visit(ScriptLine scriptLine) {
        scriptLineCount++;
        characters.add(scriptLine.getCharacterName());
    }

    @Override
    public void visit(StoryboardImage image) {
        imageCount++; // doar numaram - imaginea reala nu se incarca (Proxy)
    }

    @Override
    public void visit(BudgetItem budgetItem) {
        if (budgetItem.getAmount() != null) {
            rawBudget = rawBudget.add(budgetItem.getAmount());
            if (sceneBudget != null) {
                sceneBudget = sceneBudget.add(budgetItem.getAmount());
            }
        }
    }

    @Override
    public void visit(ShotDuration duration) {
        totalSeconds += duration.getSeconds();
        sceneSeconds += duration.getSeconds();
    }
}
