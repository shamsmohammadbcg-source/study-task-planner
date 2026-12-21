package com.studyplanner.repo;

import com.studyplanner.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * PostgreSQL-backed task repository. Spring Data supplies the CRUD methods.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {
}
