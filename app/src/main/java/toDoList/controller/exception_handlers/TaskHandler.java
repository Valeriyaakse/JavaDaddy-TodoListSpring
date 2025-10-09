package toDoList.controller.exception_handlers;

import toDoList.exception.TaskNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class TaskHandler {

    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<String> catchNotFound(TaskNotFoundException e) {
        String message = e.getMessage();
        log.error("Вызвано исключение {}, сообщение: {}", e.getClass().getSimpleName(), message);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(message);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> catchAll(Exception e) {
        String message = "Ошибка сервера";
        log.error("Вызвано исключение: {}, сообщение: {}", e.getClass().getSimpleName(), e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(message);
    }
}
