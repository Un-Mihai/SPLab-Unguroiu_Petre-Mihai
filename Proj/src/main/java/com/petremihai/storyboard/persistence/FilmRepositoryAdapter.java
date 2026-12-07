package com.petremihai.storyboard.persistence;

import com.petremihai.storyboard.model.Film;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

// Adapter: adapteaza JpaRepository (Spring Data) la interfata CrudRepository
@Component
public class FilmRepositoryAdapter implements CrudRepository<Film, Long> {
    private final FilmRepository filmRepository;

    public FilmRepositoryAdapter(FilmRepository filmRepository) {
        this.filmRepository = filmRepository;
    }

    @Override
    public List<Film> findAll() { return filmRepository.findAll(); }

    @Override
    public Optional<Film> findById(Long id) { return filmRepository.findById(id); }

    @Override
    public Film save(Film film) { return filmRepository.save(film); }

    @Override
    public void deleteById(Long id) { filmRepository.deleteById(id); }
}
