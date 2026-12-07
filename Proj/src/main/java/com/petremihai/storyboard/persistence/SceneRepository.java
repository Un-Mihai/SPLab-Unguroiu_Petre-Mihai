package com.petremihai.storyboard.persistence;

import com.petremihai.storyboard.model.Scene;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SceneRepository extends JpaRepository<Scene, Long> {
}
