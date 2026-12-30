package com.taskmanager.controller;

import com.taskmanager.model.Task;
import com.taskmanager.model.TaskPriority;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.taskmanager.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
public class TaskControllerTest {

    @MockitoBean
    private TaskService taskService;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void showTask() throws Exception{
        when(taskService.getAllTasks())
                .thenReturn(List.of());

        when(taskService.searchTasks(
                isNull(),
                isNull(),
                eq(""),
                any()
        )).thenReturn(List.of());
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks/board"));
    }

    @Test
    void createTask_returnsRedirectAndCallsService() throws Exception {

        mockMvc.perform(post("/tasks")
                        .param("title", "Test task")
                        .param("description", "Test description")
                        .param("status", "TODO")
                        .param("priority", "HIGH")
                        .param("dueDate", ""))

                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks"));

        ArgumentCaptor<Task> taskCaptor =
                ArgumentCaptor.forClass(Task.class);

        verify(taskService).createTask(taskCaptor.capture());

        Task capturedTask = taskCaptor.getValue();

        assertEquals("Test task", capturedTask.getTitle());
        assertEquals("Test description", capturedTask.getDescription());
        assertEquals(TaskPriority.HIGH, capturedTask.getPriority());
    }
    @Test
    void createTask_withInvalidTitle_returnsCreateView() throws Exception {

        mockMvc.perform(post("/tasks")
                        .param("title", "")
                        .param("description", "Test description")
                        .param("status", "TODO")
                        .param("priority", "HIGH")
                        .param("dueDate", ""))

                .andExpect(status().isOk())
                .andExpect(view().name("tasks/create"))
                .andExpect(model().attributeHasFieldErrors("task", "title"));

        verify(taskService, never()).createTask(any(Task.class));
    }

}
