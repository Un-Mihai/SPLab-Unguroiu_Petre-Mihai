package com.petremihai.storyboard.observer;

// Mesajul trimis observatorilor: ce s-a schimbat si in ce film
public record StoryboardEvent(String action, String entity, Long id, Long filmId) {}
