package ru.yandex.practicum.comments.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
public class CommentCreateDto {
    @Size(max = 64, message = "Comment text must not exceed 64 characters")
    @NotBlank(message = "Comment text is required")
    private String text;

    public CommentCreateDto(String text) {
        this.text = text;
    }
}
