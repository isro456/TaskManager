
package com.taskmanager.service;

import com.taskmanager.model.Task;
import com.taskmanager.model.TaskStatus;
import com.taskmanager.model.TaskPriority;
import com.taskmanager.repository.TaskRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void getAllTasks_returnsTaskList() {
        Task task = new Task(
                "Learn Java",
                "Study Spring",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null
        );

        when(taskRepository.findAll())
                .thenReturn(List.of(task));

        List<Task> result = taskService.getAllTasks();

        assertEquals(1, result.size());
        assertSame(task, result.get(0));

        verify(taskRepository).findAll();
    }

    @Test
    void getAllTasksWithSort_returnsSortedTaskList() {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");

        Task task = new Task(
                "Learn Mockito",
                "Write tests",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null
        );

        when(taskRepository.findAll(sort))
                .thenReturn(List.of(task));

        List<Task> result = taskService.getAllTasks(sort);

        assertEquals(1, result.size());
        assertSame(task, result.get(0));

        verify(taskRepository).findAll(sort);
    }

    @Test
    void createTask_savesTask() {
        Task task = new Task(
                "Learn Mockito",
                "Write unit tests",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null
        );

        when(taskRepository.save(task)).thenReturn(task);

        Task result = taskService.createTask(task);

        assertSame(task, result);

        verify(taskRepository).save(task);
    }

    @Test
    void getTaskById_returnsTaskWhenExists() {
        Task task = new Task(
                "Learn Java",
                "Study testing",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null
        );

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        Task result = taskService.getTaskById(1L);

        assertSame(task, result);

        verify(taskRepository).findById(1L);
    }

    @Test
    void getTaskById_throwsExceptionWhenTaskDoesNotExist() {
        when(taskRepository.findById(999L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> taskService.getTaskById(999L)
        );

        assertEquals("Task not found: 999", exception.getMessage());

        verify(taskRepository).findById(999L);
    }

    @Test
    void updateTask_updatesExistingTask() {
        Task existingTask = new Task(
                "Old title",
                "Old description",
                TaskStatus.TODO,
                TaskPriority.LOW,
                null
        );

        Task updatedTask = new Task(
                "New title",
                "New description",
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                LocalDate.of(2027, 1, 15)
        );

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(existingTask));

        when(taskRepository.save(existingTask))
                .thenReturn(existingTask);

        Task result = taskService.updateTask(1L, updatedTask);

        assertEquals("New title", result.getTitle());
        assertEquals("New description", result.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
        assertEquals(TaskPriority.HIGH, result.getPriority());
        assertEquals(
                LocalDate.of(2027, 1, 15),
                result.getDueDate()
        );

        verify(taskRepository).findById(1L);
        verify(taskRepository).save(existingTask);
    }

    @Test
    void deleteTask_deletesById() {
        taskService.deleteTask(1L);

        verify(taskRepository).deleteById(1L);
    }

    @Test
    void getTasksByStatusAndPriority_returnsFilteredTasks() {
        Task task = new Task(
                "Important task",
                "Description",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null
        );

        when(taskRepository.findByStatusAndPriority(
                TaskStatus.TODO,
                TaskPriority.HIGH
        )).thenReturn(List.of(task));

        List<Task> result = taskService.getTasksByStatusAndPriority(
                TaskStatus.TODO,
                TaskPriority.HIGH
        );

        assertEquals(1, result.size());
        assertSame(task, result.get(0));

        verify(taskRepository).findByStatusAndPriority(
                TaskStatus.TODO,
                TaskPriority.HIGH
        );
    }

    @Test
    void searchTasksByTitle_returnsMatchingTasks() {
        Sort sort = Sort.by(Sort.Direction.ASC, "title");

        Task task = new Task(
                "Learn Java",
                "Description",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null
        );

        when(taskRepository.findByTitleContainingIgnoreCase(
                "Java", sort
        )).thenReturn(List.of(task));

        List<Task> result = taskService.searchTasksByTitle("Java", sort);

        assertEquals(1, result.size());
        assertSame(task, result.get(0));

        verify(taskRepository).findByTitleContainingIgnoreCase(
                "Java", sort
        );
    }

    @Test
    void searchTasks_returnsMatchingTasks() {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");

        Task task = new Task(
                "Build API",
                "Create endpoints",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                null
        );

        when(taskRepository.searchTasks(
                TaskStatus.TODO,
                TaskPriority.HIGH,
                "API",
                sort
        )).thenReturn(List.of(task));

        List<Task> result = taskService.searchTasks(
                TaskStatus.TODO,
                TaskPriority.HIGH,
                "API",
                sort
        );

        assertEquals(1, result.size());
        assertSame(task, result.get(0));

        verify(taskRepository).searchTasks(
                TaskStatus.TODO,
                TaskPriority.HIGH,
                "API",
                sort
        );
    }
}
