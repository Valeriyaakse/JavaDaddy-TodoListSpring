package toDoList.repository;

import toDoList.entity.Task;
import toDoList.entity.TaskStatus;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task,Long> {

    List<Task> findAllByTaskStatus(TaskStatus status);

    List<Task> findAllByOrderByDeadlineAsc();

    List<Task> findAllByOrderByTaskStatusAsc();
}
