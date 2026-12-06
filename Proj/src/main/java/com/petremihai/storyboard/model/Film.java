package com.petremihai.storyboard.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Radacina arborelui (Composite)
@Entity
public class Film implements Element {
    @Id
    @GeneratedValue
    private Long id;
    private String title;
    private String director;
    private String genre;

    @OneToMany(mappedBy = "film", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<Scene> scenes = new ArrayList<>();

    protected Film() {}

    public Film(String title, String director, String genre) {
        this.title = title;
        this.director = director;
        this.genre = genre;
    }

    public void add(Scene scene) {
        scene.setFilm(this);
        scenes.add(scene);
    }

    public void remove(Scene scene) {
        scenes.remove(scene);
        scene.setFilm(null);
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
        for (Scene scene : scenes) {
            scene.accept(visitor);
        }
        visitor.leave(this);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public List<Scene> getScenes() { return scenes; }
}
