package com.petremihai.storyboard.persistence;

import com.petremihai.storyboard.model.ShotElement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShotElementRepository extends JpaRepository<ShotElement, Long> {
}
