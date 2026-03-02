package ru.yandex.practicum.posts.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PostUpdateDto {
    private Long id;
    private String title;
    private String text;
    private List<String> tags;

    public PostUpdateDto(Long id,
                String title,
                String text,
                List<String> tags,
                Integer likesCount,
                Integer commentsCount) {
        this.id = id;
        this.title = title;
        this.text = text;
        this.tags = tags;
    }
}
