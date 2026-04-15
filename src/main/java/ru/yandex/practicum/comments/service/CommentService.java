package ru.yandex.practicum.comments.service;

import ru.yandex.practicum.comments.dto.CommentCreateDto;
import ru.yandex.practicum.comments.dto.CommentDto;
import ru.yandex.practicum.comments.dto.CommentUpdateDto;

import java.util.List;

public interface CommentService {

    public CommentDto createComment(CommentCreateDto commentCreateDto, Long postId);

    public CommentDto updateCommentById(CommentUpdateDto commentUpdateDto, Long postId, Long commentId);

    public List<CommentDto> getAllCommentsByPostId(Long postId);

    public CommentDto getCommentById(Long postId, Long commentId);

    public void deleteComment(Long postId, Long commentId);
}
