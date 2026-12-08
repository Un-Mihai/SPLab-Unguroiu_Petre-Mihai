package com.petremihai.storyboard.visitor;

import java.math.BigDecimal;
import java.util.List;

public record FilmSummary(
        Long filmId,
        String title,
        int sceneCount,
        int shotCount,
        int scriptLineCount,
        int imageCount,
        int totalSeconds,
        String totalDuration,
        BigDecimal rawBudget,
        BigDecimal totalBudget,
        String costStrategy,
        List<String> characters,
        List<SceneSummary> scenes
) {
    public record SceneSummary(Long id, String title, int shotCount, int seconds, String duration,
                               BigDecimal budget) {}

    public static String formatDuration(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
