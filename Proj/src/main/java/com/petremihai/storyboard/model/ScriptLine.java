package com.petremihai.storyboard.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

// Replica din scenariu
@Entity
@DiscriminatorValue("SCRIPT")
public class ScriptLine extends ShotElement {
    private String characterName;
    @Column(length = 2000)
    private String text;

    protected ScriptLine() {}

    public ScriptLine(String characterName, String text) {
        this.characterName = characterName;
        this.text = text;
    }

    @Override
    public void accept(Visitor visitor) { visitor.visit(this); }

    public String getCharacterName() { return characterName; }
    public String getText() { return text; }
}
