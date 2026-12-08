package com.petremihai.storyboard.controllers;

import com.petremihai.storyboard.controllers.dto.ShotRequest;
import com.petremihai.storyboard.model.Shot;
import com.petremihai.storyboard.model.ShotElement;
import com.petremihai.storyboard.service.StoryboardService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shots")
public class ShotController {
    private final StoryboardService service;

    public ShotController(StoryboardService service) {
        this.service = service;
    }

    @PutMapping("/{id}")
    public Shot update(@PathVariable Long id, @RequestBody ShotRequest request) {
        return service.updateShot(id, request.title(), request.shotType());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteShot(id);
    }

    // body: {"type":"script","characterName":"Ana","text":"..."}
    //       {"type":"image","url":"...","caption":"..."}
    //       {"type":"budget","description":"...","amount":1500}
    //       {"type":"duration","seconds":20}
    @PostMapping("/{id}/elements")
    @ResponseStatus(HttpStatus.CREATED)
    public ShotElement addElement(@PathVariable Long id, @RequestBody ShotElement element) {
        return service.addElement(id, element);
    }
}
