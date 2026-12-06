package com.petremihai.storyboard.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

// Durata estimata a unui cadru, in secunde
@Entity
@DiscriminatorValue("DURATION")
public class ShotDuration extends ShotElement {
    private int seconds;

    protected ShotDuration() {}

    public ShotDuration(int seconds) {
        this.seconds = seconds;
    }

    @Override
    public void accept(Visitor visitor) { visitor.visit(this); }

    public int getSeconds() { return seconds; }
}
