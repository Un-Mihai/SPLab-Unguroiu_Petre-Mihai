package com.petremihai.storyboard.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Nod intermediar (Composite): un cadru contine elemente frunza
@Entity
public class Shot implements Element {
    @Id
    @GeneratedValue
    private Long id;
    private String title;
    private String shotType; // WIDE, MEDIUM, CLOSE_UP, ...

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    private Scene scene;

    @OneToMany(mappedBy = "shot", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ShotElement> elements = new ArrayList<>();

    protected Shot() {}

    public Shot(String title, String shotType) {
        this.title = title;
        this.shotType = shotType;
    }

    public void add(ShotElement element) {
        element.setShot(this);
        elements.add(element);
    }

    public void remove(ShotElement element) {
        elements.remove(element);
        element.setShot(null);
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        for (ShotElement element : elements) {
            element.accept(visitor);
        }
        visitor.leave(this);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getShotType() { return shotType; }
    public void setShotType(String shotType) { this.shotType = shotType; }
    public Scene getScene() { return scene; }
    void setScene(Scene scene) { this.scene = scene; }
    public List<ShotElement> getElements() { return elements; }
}
