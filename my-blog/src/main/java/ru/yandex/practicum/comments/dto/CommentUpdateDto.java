package ru.yandex.practicum.comments.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentUpdateDto {
    private Long id;
    private String text;
    private Long postId;

    public CommentUpdateDto(
            Long id,
            String text,
            Long postId) {
        this.id = id;
        this.text = text;
        this.postId = postId;
    }
}
