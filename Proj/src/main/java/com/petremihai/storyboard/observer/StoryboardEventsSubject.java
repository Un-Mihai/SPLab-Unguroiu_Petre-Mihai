package com.petremihai.storyboard.observer;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// ConcreteSubject: anunta toti clientii conectati cand arborele se modifica
@Component
public class StoryboardEventsSubject implements Subject {
    private final List<Observer> observers = new CopyOnWriteArrayList<>();

    @Override
    public void attach(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void detach(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(StoryboardEvent event) {
        for (Observer observer : observers) {
            observer.update(event);
        }
    }

    public void publish(String action, String entity, Long id, Long filmId) {
        notifyObservers(new StoryboardEvent(action, entity, id, filmId));
    }

    public int getObserverCount() {
        return observers.size();
    }
}
