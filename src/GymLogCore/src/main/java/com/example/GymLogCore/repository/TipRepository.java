package com.example.GymLogCore.repository;

import com.example.GymLogCore.domain.Tip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TipRepository extends JpaRepository<Tip, Long> {
    @Query(value = """
            WITH top_type AS (
                SELECT w.type_id
                FROM workouts w
                WHERE w.user_id = :userId
                  AND w.is_completed = TRUE
                GROUP BY w.type_id
                ORDER BY COUNT(*) DESC, w.type_id
                LIMIT 1
            )
            SELECT t.*
            FROM tips t
            WHERE t.workout_type_id IS NULL
               OR t.workout_type_id = (SELECT type_id FROM top_type)
            ORDER BY RANDOM()
            LIMIT 1
            """, nativeQuery = true)
    Optional<Tip> findRandomTipForUser(@Param("userId") Long userId);
}
