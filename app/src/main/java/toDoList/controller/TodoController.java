package toDoList.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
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

    @GetMapping("/{id}")
     public ResponseEntity<TaskDto> getTaskById (@Valid @PathVariable Long id){
        return todoService.getTaskById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Получить все задачи", description = "Возвращает список всех задач")
    @GetMapping
    public List<TaskDto> getAllTasks() {
        return todoService.getAllTasks();
    }

    @Operation(summary = "Отфильтровать задачи по статусу", description = "Возвращает список задач с определенным статусом(TODO, IN_PROGRESS, DONE")
    @GetMapping("/filter")
    public List<TaskDto> filterTaskByStatus(@RequestParam TaskStatus status) {
        return todoService.filterTaskByStatusAsc(status);
    }

    @Operation(summary = "Отсортировать задачи", description = "Возвращает список всех задач, отсортированных по: status или deadline")
    @GetMapping("/sort")
    public List<TaskDto> sortTasks(@RequestParam String by) {
        if ("status".equalsIgnoreCase(by)) {
            return todoService.sortTaskByStatusAsc();
        } else if ("deadline".equalsIgnoreCase(by)) {
            return todoService.sortTaskByDeadlineAsc();
        } else {
            throw new IllegalArgumentException("Недопустимое значение параметра сортировки: " + by);
        }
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