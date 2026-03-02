package ru.yandex.practicum.posts.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import ru.yandex.practicum.tags.dto.TagDto;

import java.util.List;

@Builder
@Getter
@Setter
public class PostDto {
    private Long id;
    private String title;
    private String text;
    private List<TagDto> tags;
    private Integer likesCount;
    private Integer commentsCount;

    public PostDto(Long id,
                String title,
                String text,
                List<TagDto> tags,
                Integer likesCount,
                Integer commentsCount) {
        this.id = id;
        this.title = title;
        this.text = text;
        this.tags = tags;
        this.likesCount = likesCount;
        this.commentsCount = commentsCount;
    }
}
