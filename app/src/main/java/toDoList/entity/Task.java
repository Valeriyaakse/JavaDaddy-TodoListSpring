package toDoList.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import jakarta.persistence.Entity;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "tasks")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_name")
    private String taskName;

    @Column(name = "task_body")
    private String taskBody;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TaskStatus taskStatus;

    @Column(name = "deadline")
    private LocalDate deadline;

    public Task(String taskName, String taskBody, LocalDate deadline){
        this.taskName = taskName;
        this.taskBody = taskBody;
        this.deadline = deadline;
        this.taskStatus = TaskStatus.TODO;
    }
}
