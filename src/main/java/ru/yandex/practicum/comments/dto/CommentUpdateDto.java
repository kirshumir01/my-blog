package ru.yandex.practicum.comments.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommentUpdateDto {
    @Size(max = 64, message = "Comment text must not exceed 64 characters")
    @NotBlank(message = "Comment text is required")
    private String text;
}
