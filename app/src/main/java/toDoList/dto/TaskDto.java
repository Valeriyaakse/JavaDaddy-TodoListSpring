package toDoList.dto;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter
public class TaskDto {
        private Long id;
        private String name;
        private String body;
        private LocalDate deadline;
        private String taskStatus;

      public TaskDto() {
      }

      public TaskDto(String name, String body, LocalDate deadline, String taskStatus) {
         this.name = name;
         this.body = body;
         this.deadline = deadline;
         this.taskStatus = taskStatus;
      }
}
