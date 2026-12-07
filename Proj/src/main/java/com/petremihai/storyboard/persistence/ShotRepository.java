package com.petremihai.storyboard.persistence;

import com.petremihai.storyboard.model.Shot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShotRepository extends JpaRepository<Shot, Long> {
}
