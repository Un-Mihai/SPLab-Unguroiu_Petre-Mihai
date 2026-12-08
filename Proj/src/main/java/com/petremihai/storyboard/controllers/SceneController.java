package com.petremihai.storyboard.controllers;

import com.petremihai.storyboard.controllers.dto.SceneRequest;
import com.petremihai.storyboard.controllers.dto.ShotRequest;
import com.petremihai.storyboard.model.Scene;
import com.petremihai.storyboard.model.Shot;
import com.petremihai.storyboard.observer.StoryboardEventsSubject;
import com.petremihai.storyboard.service.StoryboardService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/scenes")
public class SceneController {
    private final StoryboardService service;
    private final StoryboardEventsSubject events;

    public SceneController(StoryboardService service, StoryboardEventsSubject events) {
        this.service = service;
        this.events = events;
    }

    @PutMapping("/{id}")
    public Scene update(@PathVariable Long id, @RequestBody SceneRequest request) {
        Scene scene = service.updateScene(id, request.title(), request.location());
        events.publish("updated", "scene", id, scene.getFilm().getId());
        return scene;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        Long filmId = service.deleteScene(id);
        events.publish("deleted", "scene", id, filmId);
    }

    @PostMapping("/{id}/shots")
    @ResponseStatus(HttpStatus.CREATED)
    public Shot addShot(@PathVariable Long id, @RequestBody ShotRequest request) {
        Shot shot = service.addShot(id, request.title(), request.shotType());
        events.publish("created", "shot", shot.getId(), shot.getScene().getFilm().getId());
        return shot;
    }
}
