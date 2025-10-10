package toDoList.dto;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskDto {
        private Long id;
        private String name;
        private String body;
        private LocalDate deadline;
        private String taskStatus;

}
