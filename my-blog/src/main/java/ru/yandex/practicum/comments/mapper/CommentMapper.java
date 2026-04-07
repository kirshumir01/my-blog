package ru.yandex.practicum.comments.mapper;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.comments.dto.CommentCreateDto;
import ru.yandex.practicum.comments.dto.CommentDto;
import ru.yandex.practicum.comments.dto.CommentUpdateDto;
import ru.yandex.practicum.comments.model.Comment;
import ru.yandex.practicum.posts.model.Post;

@Component
public class CommentMapper {
    public static CommentDto toCommentDto(Comment comment) {
        return CommentDto.builder()
                .id(comment.getId())
                .text(comment.getText())
                .postId(comment.getPost().getId())
                .build();
    }

    public static Comment toComment(CommentCreateDto dto, Post post) {
        return Comment.builder()
                .id(null)
                .text(dto.getText())
                .post(post)
                .build();
    }

    public static Comment toCommentForUpdate(CommentUpdateDto dto, Post post, Long commentId) {
        return Comment.builder()
                .id(commentId)
                .text(dto.getText())
                .post(post)
                .build();
    }
}
