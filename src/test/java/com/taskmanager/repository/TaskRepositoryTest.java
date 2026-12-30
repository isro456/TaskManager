package com.taskmanager.repository;

import com.taskmanager.model.Task;
import com.taskmanager.model.TaskPriority;
import com.taskmanager.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
public class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void saveTask() {
        Task task = new Task(
                "Pososat",
                "O4en nado",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null
        );

        Task savedTask = taskRepository.save(task);

        assertNotNull(savedTask.getId());

        Optional<Task> foundTask = taskRepository.findById(savedTask.getId());

        assertTrue(foundTask.isPresent());
        assertEquals("Pososat", foundTask.get().getTitle());

    }

    @Test
    void findByStatusAndPriority() {
        Task task1 = new Task(
                "Task 1", "Description",
                TaskStatus.TODO, TaskPriority.HIGH, null
        );

        Task task2 = new Task(
                "Task 2", "Description",
                TaskStatus.DONE, TaskPriority.LOW, null
        );

        taskRepository.save(task1);
        taskRepository.save(task2);

        List<Task> result = taskRepository.findByStatusAndPriority(
                TaskStatus.TODO,
                TaskPriority.HIGH
        );

        assertEquals(1, result.size());
        assertEquals("Task 1", result.get(0).getTitle());
    }
}
