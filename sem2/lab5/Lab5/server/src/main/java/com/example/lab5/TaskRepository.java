package com.example.lab5;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    @EntityGraph(attributePaths = {"category", "owner"})
    List<Task> findByDeletedFalseOrderByIdAsc();

    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    Optional<Task> findByIdAndDeletedFalse(Long id);
}
