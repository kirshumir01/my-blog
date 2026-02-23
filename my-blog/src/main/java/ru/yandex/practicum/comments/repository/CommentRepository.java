package ru.yandex.practicum.comments.repository;

import ru.yandex.practicum.comments.model.Comment;

import java.util.List;
import java.util.Optional;

public interface CommentRepository {

    Optional<Comment> createComment(Comment comment);

    Optional<Comment> updateComment(Comment newComment);

    List<Comment> getAllCommentsByPostId(long postId);

    Optional<Comment> findCommentById(long commentId, long postId);

    void deleteComment(long commentId);
}
