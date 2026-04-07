package ru.yandex.practicum.comments.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
public class CommentUpdateDto {
    private String text;

    public CommentUpdateDto(
            String text) {
        this.text = text;
    }
}
