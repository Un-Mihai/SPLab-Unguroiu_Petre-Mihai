package com.petremihai.storyboard.model;

// Component din sablonul Composite: orice nod din arborele filmului
// (Film, Scene, Shot sau un element frunza) poate fi vizitat.
public interface Element {
    void accept(Visitor visitor);
}
