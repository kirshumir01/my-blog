package ru.yandex.practicum.posts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostUpdateDto {
    @NotNull
    private Long id;
    @Size(max = 64, message = "Post title must not exceed 64 characters")
    @NotBlank(message = "Title is required")
    private String title;
    @Size(max = 256, message = "Post text must not exceed 256 characters")
    @NotBlank(message = "Text is required")
    private String text;
    private List<String> tags;
}
