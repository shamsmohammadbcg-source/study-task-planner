package com.studyplanner.service;

import com.studyplanner.model.Task;
import com.studyplanner.repo.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Task business logic backed by PostgreSQL.
 */
@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Task> getAll() {
        List<Task> tasks = repository.findAll();
        tasks.sort(Comparator
                .comparing(Task::getDueDate, Comparator.nullsLast(String::compareTo))
                .thenComparing(Task::getPriority, Comparator.nullsLast(String::compareTo))
                .thenComparingLong(Task::getId));
        return tasks;
    }

    @Transactional
    public Task create(String title, String dueDate, String priority) {
        // PostgreSQL assigns the ID instead of the service calculating it.
        return repository.save(new Task(0L, title, dueDate, priority, false));
    }

    @Transactional
    public Optional<Task> update(long id, Task updated) {
        return repository.findById(id).map(existing -> {
            existing.setTitle(updated.getTitle());
            existing.setDueDate(updated.getDueDate());
            existing.setPriority(updated.getPriority());
            existing.setDone(updated.isDone());
            return existing;
        });
    }

    @Transactional
    public boolean delete(long id) {
        return repository.findById(id).map(task -> {
            repository.delete(task);
            return true;
        }).orElse(false);
    }
}
