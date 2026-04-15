package ru.yandex.practicum.comments.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.comments.dto.CommentCreateDto;
import ru.yandex.practicum.comments.dto.CommentDto;
import ru.yandex.practicum.comments.dto.CommentUpdateDto;
import ru.yandex.practicum.comments.mapper.CommentMapper;
import ru.yandex.practicum.comments.model.Comment;
import ru.yandex.practicum.comments.repository.CommentRepository;
import ru.yandex.practicum.exception.NotFoundException;
import ru.yandex.practicum.posts.repository.PostRepository;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    public CommentServiceImpl(
            CommentRepository commentRepository,
            PostRepository postRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
    }

    @Override
    @Transactional
    public CommentDto createComment(CommentCreateDto commentCreateDto, Long postId) {
        checkPostExisting(postId);

        Comment commentForCreate = CommentMapper.toComment(commentCreateDto, postId);
        Comment createdComment = commentRepository.save(commentForCreate);

        return CommentMapper.toCommentDto(createdComment);
    }

    @Override
    @Transactional
    public CommentDto updateCommentById(CommentUpdateDto commentUpdateDto, Long postId, Long commentId) {
        checkPostExisting(postId);

        commentRepository.findCommentById(commentId, postId).orElseThrow(
                () -> new NotFoundException(
                        String.format("Comment not found by id = %d for post id = %d", commentId, postId)));;

        Comment commentForUpdate = CommentMapper.toCommentForUpdate(commentUpdateDto, postId, commentId);
        Comment updatedComment = commentRepository.save(commentForUpdate);

        return CommentMapper.toCommentDto(updatedComment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentDto> getAllCommentsByPostId(Long postId) {
        checkPostExisting(postId);

        return commentRepository.getAllCommentsByPostId(postId)
                .stream()
                .map(CommentMapper::toCommentDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CommentDto getCommentById(Long postId, Long commentId) {
        checkPostExisting(postId);

        Comment comment = commentRepository.findCommentById(commentId, postId)
                .orElseThrow(() -> new NotFoundException(
                        String.format("Comment not found by id = %d for post id = %d", commentId, postId)));

        return CommentMapper.toCommentDto(comment);
    }

    @Override
    @Transactional
    public void deleteComment(Long postId, Long commentId) {
        checkPostExisting(postId);

        Comment comment = commentRepository.findCommentById(commentId, postId)
                .orElseThrow(() -> new NotFoundException(
                        String.format("Comment not found by id = %d for post id = %d", commentId, postId)));

        commentRepository.delete(comment);
    }

    private void checkPostExisting(Long postId) {
        if (postRepository.findPostById(postId).isEmpty()) {
            throw new NotFoundException(String.format("Post not found by id = %d", postId));
        }
    }
}
