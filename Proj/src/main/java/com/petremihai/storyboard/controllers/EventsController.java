package com.petremihai.storyboard.controllers;

import com.petremihai.storyboard.observer.SseObserver;
import com.petremihai.storyboard.observer.StoryboardEventsSubject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

// Fiecare client care deschide /api/events devine un Observer
@RestController
public class EventsController {
    private final StoryboardEventsSubject subject;

    public EventsController(StoryboardEventsSubject subject) {
        this.subject = subject;
    }

    @GetMapping("/api/events")
    public SseEmitter events() {
        SseEmitter emitter = new SseEmitter(0L);
        SseObserver observer = new SseObserver(emitter, subject);
        subject.attach(observer);
        emitter.onCompletion(() -> subject.detach(observer));
        emitter.onTimeout(() -> subject.detach(observer));
        emitter.onError(e -> subject.detach(observer));
        try {
            // primul mesaj: confirma conexiunea catre client
            emitter.send(SseEmitter.event().name("connected").data("ok"));
        } catch (IOException e) {
            subject.detach(observer);
        }
        return emitter;
    }
}
