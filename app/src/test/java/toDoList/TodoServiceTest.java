package toDoList;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import toDoList.dto.TaskDto;
import toDoList.dto.TaskMapper;
import toDoList.entity.Task;
import toDoList.entity.TaskStatus;
import toDoList.exception.TaskNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import toDoList.repository.TaskRepository;
import toDoList.service.TodoService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TodoServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TodoService todoService;


    @Test
   public void getAllTasks_ShouldReturnOfTaskDto_Success(){
        List<Task> tasks = List.of(
                new Task("Task1", "TaskBody1", LocalDate.now()),
                new Task("Task2", "TaskBody2", LocalDate.now().plusDays(1)),
                new Task("Task3", "TaskBody3", LocalDate.now().plusDays(2))
        );
        when(taskRepository.findAll()).thenReturn(tasks);
        when(taskMapper.toDto(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            return new TaskDto(null, task.getTaskName(), task.getTaskBody(), task.getDeadline(), null);
        });
        List<TaskDto> findTaskDto = todoService.getAllTasks();
        Assertions.assertEquals(tasks.size(), findTaskDto.size());
        for (int i = 0; i < tasks.size(); i++) {
            Assertions.assertEquals(tasks.get(i).getTaskName(), findTaskDto.get(i).getName());
        }
        verify(taskRepository, times(1)).findAll();
    }

    @Test
    public void save_ShouldConvertDtoToEntityAndBack() {
        TaskDto dto = new TaskDto(1L, "New Task", "New Description", LocalDate.now(), "TODO");

        Task savedEntity = new Task("New Task", "New Description", LocalDate.now());
        savedEntity.setId(1L);

        when(taskMapper.toEntity(any())).thenReturn(savedEntity);
        when(taskMapper.toDto(any(Task.class))).thenReturn(dto);
        when(taskRepository.save(any(Task.class))).thenReturn(savedEntity);

        TaskDto result = todoService.save(dto);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(dto.getName(), result.getName());
        Assertions.assertEquals(1L, result.getId());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    public void getTaskById_TaskExists_ReturnsTaskDto() {
        Long id = 1L;
        Task task = new Task("Task1", "Body1", LocalDate.now());
        task.setId(id);
        TaskDto dto = new TaskDto(id, task.getTaskName(), task.getTaskBody(), task.getDeadline(), "TODO");
        when(taskRepository.findById(id)).thenReturn(Optional.of(task));
        when(taskMapper.toDto(task)).thenReturn(dto);
        Optional<TaskDto> result = todoService.getTaskById(id);

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(task.getTaskName(), result.get().getName());
        verify(taskRepository, times(1)).findById(id);
    }

    @Test
    public void getTaskById_TaskDoesNotExist_ReturnsEmptyOptional() {
        Long id = 2L;
        when(taskRepository.findById(id)).thenReturn(Optional.empty());

        Optional<TaskDto> result = todoService.getTaskById(id);

        Assertions.assertTrue(result.isEmpty());
        verify(taskRepository, times(1)).findById(id);
    }

    @Test
    public void sortTaskByDeadlineAsc_Success() {
        TaskStatus status = TaskStatus.DONE;
        List<Task> tasks = List.of(
                new Task("Task1", "TaskBody1", LocalDate.now()),
                new Task("Task2", "TaskBody2", LocalDate.now().plusDays(1)),
                new Task("Task3", "TaskBody3", LocalDate.now().plusDays(2))
        );
        tasks.forEach(task -> task.setTaskStatus(status));
        when(taskRepository.findAllByOrderByTaskStatusAsc()).thenReturn(tasks);
        when(taskMapper.toDto(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            return new TaskDto(null, task.getTaskName(), task.getTaskBody(), task.getDeadline(), task.getTaskStatus().name());
        });
        List<TaskDto> sortedTaskByStatus = todoService.sortTaskByStatusAsc();
        Assertions.assertEquals(tasks.size(), sortedTaskByStatus.size());
        for (int i = 0; i < tasks.size(); i++) {
            Assertions.assertEquals(tasks.get(i).getTaskName(), sortedTaskByStatus.get(i).getName());
        }
        verify(taskRepository, times(1)).findAllByOrderByTaskStatusAsc();
    }

    @Test
    public void sortTaskByDeadline_Success() {
        List<Task> tasks = List.of(
                new Task("Task1", "TaskBody1", LocalDate.now()),
                new Task("Task2", "TaskBody2", LocalDate.now().plusDays(1)),
                new Task("Task3", "TaskBody3", LocalDate.now().plusDays(2))
        );
        when(taskRepository.findAllByOrderByDeadlineAsc()).thenReturn(tasks);
        when(taskMapper.toDto(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            return new TaskDto(null, task.getTaskName(), task.getTaskBody(), task.getDeadline(), null);
        });
        List<TaskDto> sortedTaskByDeadline = todoService.sortTaskByDeadlineAsc();
        Assertions.assertEquals(tasks.size(), sortedTaskByDeadline.size());
        for (int i = 0; i < tasks.size(); i++) {
            Assertions.assertEquals(tasks.get(i).getTaskName(),sortedTaskByDeadline.get(i).getName());
        }
        verify(taskRepository, times(1)).findAllByOrderByDeadlineAsc();
    }

    @Test
    public void filterTaskByStatus_Success(){
        TaskStatus status = TaskStatus.DONE;
        List<Task> tasks = List.of(
                new Task("Task1", "TaskBody1", LocalDate.now()),
                new Task("Task2", "TaskBody2", LocalDate.now().plusDays(1)),
                new Task("Task3", "TaskBody3", LocalDate.now().plusDays(2))
        );
        tasks.forEach(task -> task.setTaskStatus(status));
        when(taskRepository.findAllByTaskStatus(status)).thenReturn(tasks);
        when(taskMapper.toDto(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            return new TaskDto(null, task.getTaskName(), task.getTaskBody(), task.getDeadline(), null);
        });
        List<TaskDto> filteredTasksByStatus = todoService.filterTaskByStatusAsc(status);
        Assertions.assertEquals(tasks.size(), filteredTasksByStatus.size());
        for (int i = 0; i < tasks.size(); i++) {
            Assertions.assertEquals(tasks.get(i).getTaskName(), filteredTasksByStatus.get(i).getName());
        }
        verify(taskRepository, times(1)).findAllByTaskStatus(status);
    }

    @Test
    public void deleteTask_TaskExist_Success() {
        Task task = new Task();
        Long id = 1L;
        task.setId(id);
        when(taskRepository.existsById(id)).thenReturn(true);
//        doNothing().when(taskRepository).deleteById(id);
        todoService.deleteTask(id);
        verify(taskRepository, times(1)).deleteById(id);
    }

    @Test
    public  void deleteTask_TaskNotFound(){
        Long id = 1L;
        when(taskRepository.existsById(id)).thenReturn(false);
        Assertions.assertThrows(TaskNotFoundException.class, () ->  todoService.deleteTask(id));
        verify(taskRepository, never()).deleteById(anyLong());
    }


}
