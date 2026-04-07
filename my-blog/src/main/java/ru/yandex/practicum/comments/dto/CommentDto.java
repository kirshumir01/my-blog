package ru.yandex.practicum.comments.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
public class CommentDto {
    private Long id;
    private String text;
    private Long postId;

    public CommentDto(
            Long id,
            String text,
            Long postId) {
        this.id = id;
        this.text = text;
        this.postId = postId;
    }
}
