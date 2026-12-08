package com.petremihai.storyboard.observer;

public interface Subject {
    void attach(Observer observer);
    void detach(Observer observer);
    void notifyObservers(StoryboardEvent event);
}
