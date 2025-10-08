package toDoList.controller;

import toDoList.dto.TaskDto;
import toDoList.entity.TaskStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import toDoList.service.TodoService;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@AllArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @Operation(summary = "Получить все задачи", description = "Возвращает список всех задач")
    @GetMapping
    public List<TaskDto> getAllTasks() {
        return todoService.getAllTasks();
    }

    @Operation(summary = "Отфильтровать задачи по статусу", description = "Возвращает список задач с определенным статусом")
    @GetMapping("/filter")
    public List<TaskDto> filterTaskByStatus(@RequestParam TaskStatus status) {
        return todoService.filterTaskByStatusAsc(status);
    }

    @Operation(summary = "Отсортировать задачи по статусу", description = "Возвращает список всех задач, отсортированных по статусу")
    @GetMapping("/sort/status")
    public List<TaskDto> sortTaskByStatus() {
        return todoService.sortTaskByStatusAsc();
    }

    @Operation(summary = "Отсортировать задачи по сроку", description = "Возвращает список всех задач, отсортированных по сроку")
    @GetMapping("/sort/deadline")
    public List<TaskDto> sortTaskByDeadline() {
        return todoService.sortTaskByDeadlineAsc();
    }

    @Operation(summary = "Создать новую задачу", description = "Создает новую задачу с заданными параметрами")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Задача успешно создана"),
            @ApiResponse(responseCode = "400", description = "Неверные данные запроса")
    })
    @PostMapping
    public ResponseEntity<TaskDto> createTask(@RequestBody TaskDto taskDto) {
        TaskDto saved = todoService.save(taskDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @Operation(summary = "Удалить задачу по ID", description = "Удаляет задачу по ее уникальному идентификатору")
    @ApiResponse(responseCode = "200", description = "Задача успешно удалена")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTask(@PathVariable Long id) {
        if (todoService.getTaskById(id).isPresent()){
            todoService.deleteTask(id);
            return ResponseEntity.ok("Задача удалена");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Задача не найдена");
    }

    @Operation(summary = "Обновить задачу по ID", description = "Обновляет задачу по ее уникальному идентификатору")
    @ApiResponse(responseCode = "200", description = "Задача успешно обновлена")
    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(@PathVariable Long id, @RequestBody TaskDto taskDto) {
        return todoService.getTaskById(id)
                .map(existing -> {
                    taskDto.setId(id);
                    TaskDto updated = todoService.save(taskDto);
                    return ResponseEntity.ok(updated);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}