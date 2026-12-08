package com.petremihai.storyboard.controllers;

import com.petremihai.storyboard.controllers.dto.FilmInfo;
import com.petremihai.storyboard.controllers.dto.FilmRequest;
import com.petremihai.storyboard.controllers.dto.SceneRequest;
import com.petremihai.storyboard.model.Film;
import com.petremihai.storyboard.model.Scene;
import com.petremihai.storyboard.observer.StoryboardEventsSubject;
import com.petremihai.storyboard.service.StoryboardService;
import com.petremihai.storyboard.strategy.CostStrategyResolver;
import com.petremihai.storyboard.visitor.FilmSummary;
import com.petremihai.storyboard.visitor.FilmSummaryVisitor;
import com.petremihai.storyboard.visitor.TreeRenderVisitor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/films")
public class FilmController {
    private final StoryboardService service;
    private final StoryboardEventsSubject events;
    private final CostStrategyResolver costStrategies;

    public FilmController(StoryboardService service, CostStrategyResolver costStrategies,
                          StoryboardEventsSubject events) {
        this.service = service;
        this.events = events;
        this.costStrategies = costStrategies;
    }

    @GetMapping
    public List<FilmInfo> getAll() {
        return service.findAllFilms().stream().map(FilmInfo::of).toList();
    }

    // arborele complet: film -> scene -> cadre -> elemente
    @GetMapping("/{id}")
    public Film getById(@PathVariable Long id) {
        return service.getFilm(id);
    }

    // arborele ca text indentat, construit cu TreeRenderVisitor
    @GetMapping(value = "/{id}/render", produces = MediaType.TEXT_PLAIN_VALUE)
    public String render(@PathVariable Long id) {
        TreeRenderVisitor visitor = new TreeRenderVisitor();
        service.getFilm(id).accept(visitor);
        return visitor.getResult();
    }

    // rezumatul filmului, calculat cu FilmSummaryVisitor + CostStrategy
    @GetMapping("/{id}/summary")
    public FilmSummary summary(@PathVariable Long id, @RequestParam(defaultValue = "raw") String cost) {
        FilmSummaryVisitor visitor = new FilmSummaryVisitor(costStrategies.resolve(cost));
        service.getFilm(id).accept(visitor);
        return visitor.getSummary();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Film create(@RequestBody FilmRequest request) {
        Film film = service.createFilm(request.title(), request.director(), request.genre());
        events.publish("created", "film", film.getId(), film.getId());
        return film;
    }

    @PutMapping("/{id}")
    public Film update(@PathVariable Long id, @RequestBody FilmRequest request) {
        Film film = service.updateFilm(id, request.title(), request.director(), request.genre());
        events.publish("updated", "film", id, id);
        return film;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteFilm(id);
        events.publish("deleted", "film", id, id);
    }

    @PostMapping("/{id}/scenes")
    @ResponseStatus(HttpStatus.CREATED)
    public Scene addScene(@PathVariable Long id, @RequestBody SceneRequest request) {
        Scene scene = service.addScene(id, request.title(), request.location());
        events.publish("created", "scene", scene.getId(), id);
        return scene;
    }
}
