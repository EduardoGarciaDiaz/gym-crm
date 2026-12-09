package com.epam.gym_crm.repositories;

import com.epam.gym_crm.entities.Trainee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ITraineeRepository extends JpaRepository<Trainee, Long> {
    boolean existsByUsername(String username);
    Optional<Trainee> findByUsername(String username);
    long deleteByUsername(String username);

    /** Trainees que tienen al menos un training con el trainer (su lista de trainees). */
    @Query("""
            select t from Trainee t
            where exists (
                select 1 from Training tr
                where tr.trainee = t and tr.trainer.username = :username
            )
            order by t.username
            """)
    List<Trainee> findTraineesOfTrainer(@Param("username") String username);
}
