package com.petremihai.storyboard.controllers;

import com.petremihai.storyboard.model.ShotElement;
import com.petremihai.storyboard.model.StoryboardImage;
import com.petremihai.storyboard.observer.StoryboardEventsSubject;
import com.petremihai.storyboard.service.StoryboardService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/elements")
public class ElementController {
    private final StoryboardService service;
    private final StoryboardEventsSubject events;

    public ElementController(StoryboardService service, StoryboardEventsSubject events) {
        this.service = service;
        this.events = events;
    }

    @GetMapping("/{id}")
    public ShotElement getById(@PathVariable Long id) {
        return service.getElement(id);
    }

    // abia aici imaginea reala este incarcata, prin StoryboardImageProxy
    @GetMapping("/{id}/preview")
    public Map<String, String> preview(@PathVariable Long id) {
        if (!(service.getElement(id) instanceof StoryboardImage image)) {
            throw new IllegalArgumentException("element " + id + " is not an image");
        }
        return Map.of("url", image.getUrl(), "result", image.getResource().load());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        Long filmId = service.deleteElement(id);
        events.publish("deleted", "element", id, filmId);
    }
}
