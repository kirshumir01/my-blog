package ru.yandex.practicum.comments.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentCreateDto {
    private String text;
    private Long postId;

    public CommentCreateDto(
            String text,
            Long postId) {
        this.text = text;
        this.postId = postId;
    }
}
