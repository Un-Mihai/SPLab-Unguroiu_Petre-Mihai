package com.petremihai.storyboard.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;

// Frunza (Leaf) din Composite. Toate tipurile de elemente sunt salvate
// in acelasi tabel (SINGLE_TABLE), ca BaseElement din book project.
// In JSON tipul este dat de campul "type".
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "element_type")
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ScriptLine.class, name = "script"),
        @JsonSubTypes.Type(value = StoryboardImage.class, name = "image"),
        @JsonSubTypes.Type(value = BudgetItem.class, name = "budget"),
        @JsonSubTypes.Type(value = ShotDuration.class, name = "duration")
})
public abstract class ShotElement implements Element {
    @Id
    @GeneratedValue
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    private Shot shot;

    public Long getId() { return id; }
    public Shot getShot() { return shot; }
    void setShot(Shot shot) { this.shot = shot; }
}
