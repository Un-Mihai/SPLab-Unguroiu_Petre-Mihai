package com.petremihai.storyboard.controllers;

import com.petremihai.storyboard.controllers.dto.FilmRequest;
import com.petremihai.storyboard.controllers.dto.SceneRequest;
import com.petremihai.storyboard.model.Film;
import com.petremihai.storyboard.model.Scene;
import com.petremihai.storyboard.service.StoryboardService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/films")
public class FilmController {
    private final StoryboardService service;

    public FilmController(StoryboardService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Film create(@RequestBody FilmRequest request) {
        return service.createFilm(request.title(), request.director(), request.genre());
    }

    @PutMapping("/{id}")
    public Film update(@PathVariable Long id, @RequestBody FilmRequest request) {
        return service.updateFilm(id, request.title(), request.director(), request.genre());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteFilm(id);
    }

    @PostMapping("/{id}/scenes")
    @ResponseStatus(HttpStatus.CREATED)
    public Scene addScene(@PathVariable Long id, @RequestBody SceneRequest request) {
        return service.addScene(id, request.title(), request.location());
    }
}
