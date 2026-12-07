package com.petremihai.storyboard.persistence;

import com.petremihai.storyboard.model.Film;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FilmRepository extends JpaRepository<Film, Long> {
}
