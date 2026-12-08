package com.petremihai.storyboard.controllers.dto;

import com.petremihai.storyboard.model.Film;

// Varianta scurta a unui film, pentru lista de filme
public record FilmInfo(Long id, String title, String director, String genre, int sceneCount) {
    public static FilmInfo of(Film film) {
        return new FilmInfo(film.getId(), film.getTitle(), film.getDirector(), film.getGenre(),
                film.getScenes().size());
    }
}
