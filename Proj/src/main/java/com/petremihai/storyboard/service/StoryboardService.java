package com.petremihai.storyboard.service;

import com.petremihai.storyboard.model.*;
import com.petremihai.storyboard.persistence.CrudRepository;
import com.petremihai.storyboard.persistence.SceneRepository;
import com.petremihai.storyboard.persistence.ShotElementRepository;
import com.petremihai.storyboard.persistence.ShotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

// Operatiile pe arborele filmului. Dependintele sunt injectate prin
// constructor (Dependency Injection - Lab 4).
@Service
@Transactional
public class StoryboardService {
    private final CrudRepository<Film, Long> films;
    private final SceneRepository scenes;
    private final ShotRepository shots;
    private final ShotElementRepository elements;

    public StoryboardService(CrudRepository<Film, Long> films, SceneRepository scenes,
                             ShotRepository shots, ShotElementRepository elements) {
        this.films = films;
        this.scenes = scenes;
        this.shots = shots;
        this.elements = elements;
    }

    // ---------- Film ----------

    @Transactional(readOnly = true)
    public List<Film> findAllFilms() {
        return films.findAll();
    }

    @Transactional(readOnly = true)
    public Film getFilm(Long id) {
        return films.findById(id).orElseThrow(() -> new NotFoundException("Film", id));
    }

    public Film createFilm(String title, String director, String genre) {
        requireText(title, "title");
        return films.save(new Film(title.trim(), director, genre));
    }

    public Film updateFilm(Long id, String title, String director, String genre) {
        requireText(title, "title");
        Film film = getFilm(id);
        film.setTitle(title.trim());
        film.setDirector(director);
        film.setGenre(genre);
        return film;
    }

    public void deleteFilm(Long id) {
        getFilm(id);
        films.deleteById(id);
    }

    // ---------- Scene ----------

    public Scene addScene(Long filmId, String title, String location) {
        requireText(title, "title");
        Film film = getFilm(filmId);
        Scene scene = new Scene(title.trim(), location);
        film.add(scene);
        return scenes.save(scene);
    }

    public Scene updateScene(Long id, String title, String location) {
        requireText(title, "title");
        Scene scene = getScene(id);
        scene.setTitle(title.trim());
        scene.setLocation(location);
        return scene;
    }

    public Long deleteScene(Long id) {
        Scene scene = getScene(id);
        Film film = scene.getFilm();
        film.remove(scene);
        return film.getId();
    }

    private Scene getScene(Long id) {
        return scenes.findById(id).orElseThrow(() -> new NotFoundException("Scene", id));
    }

    // ---------- Shot ----------

    public Shot addShot(Long sceneId, String title, String shotType) {
        requireText(title, "title");
        Scene scene = getScene(sceneId);
        Shot shot = new Shot(title.trim(), shotType);
        scene.add(shot);
        return shots.save(shot);
    }

    public Shot updateShot(Long id, String title, String shotType) {
        requireText(title, "title");
        Shot shot = getShot(id);
        shot.setTitle(title.trim());
        shot.setShotType(shotType);
        return shot;
    }

    public Long deleteShot(Long id) {
        Shot shot = getShot(id);
        Scene scene = shot.getScene();
        scene.remove(shot);
        return scene.getFilm().getId();
    }

    private Shot getShot(Long id) {
        return shots.findById(id).orElseThrow(() -> new NotFoundException("Shot", id));
    }

    // ---------- Elemente frunza ----------

    public ShotElement addElement(Long shotId, ShotElement element) {
        validate(element);
        Shot shot = getShot(shotId);
        shot.add(element);
        return elements.save(element);
    }

    public Long deleteElement(Long id) {
        ShotElement element = elements.findById(id).orElseThrow(() -> new NotFoundException("Element", id));
        Shot shot = element.getShot();
        shot.remove(element);
        return shot.getScene().getFilm().getId();
    }

    @Transactional(readOnly = true)
    public ShotElement getElement(Long id) {
        return elements.findById(id).orElseThrow(() -> new NotFoundException("Element", id));
    }

    // ---------- validare ----------

    private static void validate(ShotElement element) {
        if (element == null) {
            throw new IllegalArgumentException("element body is required");
        }
        if (element instanceof ScriptLine line) {
            requireText(line.getCharacterName(), "characterName");
            requireText(line.getText(), "text");
        } else if (element instanceof StoryboardImage image) {
            requireText(image.getUrl(), "url");
        } else if (element instanceof BudgetItem item) {
            requireText(item.getDescription(), "description");
            if (item.getAmount() == null || item.getAmount().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("amount must be >= 0");
            }
        } else if (element instanceof ShotDuration duration) {
            if (duration.getSeconds() <= 0) {
                throw new IllegalArgumentException("seconds must be > 0");
            }
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
    }
}
