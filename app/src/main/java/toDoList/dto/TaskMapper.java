package toDoList.dto;

import toDoList.entity.Task;
import toDoList.entity.TaskStatus;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {
    public TaskDto toDto(Task task) {
        if (task == null) return null;

        TaskDto dto = new TaskDto();
        dto.setId(task.getId());
        dto.setName(task.getTaskName());
        dto.setBody(task.getTaskBody());
        dto.setDeadline(task.getDeadline());
        dto.setTaskStatus(task.getTaskStatus() != null ? task.getTaskStatus().name() : null);
        return dto;
    }

    public Task toEntity(TaskDto dto) {
        if (dto == null) return null;

        Task task = new Task();
        task.setId(dto.getId());
        task.setTaskName(dto.getName());
        task.setTaskBody(dto.getBody());
        task.setDeadline(dto.getDeadline());
        if (dto.getTaskStatus() != null) {
            task.setTaskStatus(TaskStatus.valueOf(dto.getTaskStatus()));
        } else {
            task.setTaskStatus(TaskStatus.TODO);
        }
        return task;
    }
}
