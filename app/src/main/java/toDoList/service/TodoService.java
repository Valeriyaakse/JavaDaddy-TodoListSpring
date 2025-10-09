package toDoList.service;

import toDoList.dto.TaskDto;
import toDoList.dto.TaskMapper;
import toDoList.entity.Task;
import toDoList.entity.TaskStatus;
import toDoList.exception.TaskNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import toDoList.repository.TaskRepository;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TodoService {
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public Optional<TaskDto> getTaskById(Long id) {
        return taskRepository.findById(id).map(taskMapper::toDto);
    }

    @Transactional
    public TaskDto save(TaskDto taskDto) {
        Task task = taskMapper.toEntity(taskDto);
        Task saved = taskRepository.save(task);
        return taskMapper.toDto(saved);
    }

    public List<TaskDto> getAllTasks() {
        return taskRepository.findAll().stream().map(taskMapper::toDto).toList();
    }

    public List<TaskDto> sortTaskByDeadlineAsc(){
        return  taskRepository.findAllByOrderByDeadlineAsc().stream().map(taskMapper::toDto).toList();
    }

    public List<TaskDto> sortTaskByStatusAsc(){
        return taskRepository.findAllByOrderByTaskStatusAsc().stream().map(taskMapper::toDto).toList();
    }

    public List<TaskDto> filterTaskByStatusAsc(TaskStatus status){
       return taskRepository.findAllByTaskStatus(status).stream().map(taskMapper::toDto).toList();
    }

    @Transactional
    public void deleteTask(Long id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
        }
        else throw new TaskNotFoundException("Задача не найдена");

    }
}





