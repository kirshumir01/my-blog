package ru.yandex.practicum.posts.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PostCreateDto {
    private String title;
    private String text;
    private List<String> tags;

    public PostCreateDto(Long id,
                String title,
                String text,
                List<String> tags,
                Integer likesCount,
                Integer commentsCount) {
        this.title = title;
        this.text = text;
        this.tags = tags;
    }
}
