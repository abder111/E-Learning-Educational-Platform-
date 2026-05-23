package com.example.platform.repository;

import com.example.platform.model.Flashcard;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FlashcardRepository extends JpaRepository<Flashcard, Long> {
    List<Flashcard> findByCourseId(Long courseId);

    void deleteByCourseId(Long courseId);
}
