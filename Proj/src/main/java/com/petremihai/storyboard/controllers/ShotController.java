package com.petremihai.storyboard.controllers;

import com.petremihai.storyboard.controllers.dto.ShotRequest;
import com.petremihai.storyboard.model.Shot;
import com.petremihai.storyboard.model.ShotElement;
import com.petremihai.storyboard.observer.StoryboardEventsSubject;
import com.petremihai.storyboard.service.StoryboardService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shots")
public class ShotController {
    private final StoryboardService service;
    private final StoryboardEventsSubject events;

    public ShotController(StoryboardService service, StoryboardEventsSubject events) {
        this.service = service;
        this.events = events;
    }

    @PutMapping("/{id}")
    public Shot update(@PathVariable Long id, @RequestBody ShotRequest request) {
        Shot shot = service.updateShot(id, request.title(), request.shotType());
        events.publish("updated", "shot", id, shot.getScene().getFilm().getId());
        return shot;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        Long filmId = service.deleteShot(id);
        events.publish("deleted", "shot", id, filmId);
    }

    // body: {"type":"script","characterName":"Ana","text":"..."}
    //       {"type":"image","url":"...","caption":"..."}
    //       {"type":"budget","description":"...","amount":1500}
    //       {"type":"duration","seconds":20}
    @PostMapping("/{id}/elements")
    @ResponseStatus(HttpStatus.CREATED)
    public ShotElement addElement(@PathVariable Long id, @RequestBody ShotElement element) {
        ShotElement created = service.addElement(id, element);
        events.publish("created", "element", created.getId(), created.getShot().getScene().getFilm().getId());
        return created;
    }
}
