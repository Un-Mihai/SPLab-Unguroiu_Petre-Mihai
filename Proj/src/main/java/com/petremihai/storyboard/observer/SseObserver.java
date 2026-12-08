package com.petremihai.storyboard.observer;

import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

// ConcreteObserver: trimite evenimentul (JSON) catre browser prin SSE
public class SseObserver implements Observer {
    private final SseEmitter emitter;
    private final Subject subject;

    public SseObserver(SseEmitter emitter, Subject subject) {
        this.emitter = emitter;
        this.subject = subject;
    }

    @Override
    public void update(StoryboardEvent event) {
        try {
            emitter.send(SseEmitter.event().name("storyboard").data(event, MediaType.APPLICATION_JSON));
        } catch (Exception e) {
            // clientul s-a deconectat
            subject.detach(this);
            emitter.completeWithError(e);
        }
    }
}
