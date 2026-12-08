package com.petremihai.storyboard.controllers;

import com.petremihai.storyboard.controllers.dto.SceneRequest;
import com.petremihai.storyboard.controllers.dto.ShotRequest;
import com.petremihai.storyboard.model.Scene;
import com.petremihai.storyboard.model.Shot;
import com.petremihai.storyboard.service.StoryboardService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/scenes")
public class SceneController {
    private final StoryboardService service;

    public SceneController(StoryboardService service) {
        this.service = service;
    }

    @PutMapping("/{id}")
    public Scene update(@PathVariable Long id, @RequestBody SceneRequest request) {
        return service.updateScene(id, request.title(), request.location());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteScene(id);
    }

    @PostMapping("/{id}/shots")
    @ResponseStatus(HttpStatus.CREATED)
    public Shot addShot(@PathVariable Long id, @RequestBody ShotRequest request) {
        return service.addShot(id, request.title(), request.shotType());
    }
}
