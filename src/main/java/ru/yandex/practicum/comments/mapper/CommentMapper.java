package ru.yandex.practicum.comments.mapper;

import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.comments.dto.CommentCreateDto;
import ru.yandex.practicum.comments.dto.CommentDto;
import ru.yandex.practicum.comments.dto.CommentUpdateDto;
import ru.yandex.practicum.comments.model.Comment;

@Component
public class CommentMapper {

    public static CommentDto toCommentDto(Comment comment) {
        return CommentDto.builder()
                .id(comment.getId())
                .text(comment.getText())
                .postId(comment.getPost() != null ? comment.getPost().getId() : null)
                .build();
    }

    public static Comment toComment(CommentCreateDto dto, Long postId) {
        return Comment.builder()
                .text(dto.getText())
                .post(AggregateReference.to(postId))
                .build();
    }

    public static Comment toCommentForUpdate(CommentUpdateDto dto, Long postId, Long commentId) {
        return Comment.builder()
                .id(commentId)
                .text(dto.getText())
                .post(AggregateReference.to(postId))
                .build();
    }
}
