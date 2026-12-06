package com.petremihai.storyboard.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Nod intermediar (Composite): o scena contine cadre
@Entity
public class Scene implements Element {
    @Id
    @GeneratedValue
    private Long id;
    private String title;
    private String location;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    private Film film;

    @OneToMany(mappedBy = "scene", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<Shot> shots = new ArrayList<>();

    protected Scene() {}

    public Scene(String title, String location) {
        this.title = title;
        this.location = location;
    }

    public void add(Shot shot) {
        shot.setScene(this);
        shots.add(shot);
    }

    public void remove(Shot shot) {
        shots.remove(shot);
        shot.setScene(null);
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        for (Shot shot : shots) {
            shot.accept(visitor);
        }
        visitor.leave(this);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Film getFilm() { return film; }
    void setFilm(Film film) { this.film = film; }
    public List<Shot> getShots() { return shots; }
}
