package ru.yandex.practicum.comments.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.conversion.DbActionExecutionException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import ru.yandex.practicum.comments.model.Comment;
import ru.yandex.practicum.posts.model.Post;
import ru.yandex.practicum.posts.repository.PostRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@DataJdbcTest
@Sql(scripts = "/sql/clear.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class CommentRepositoryTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    CommentRepository commentRepository;

    @Autowired
    PostRepository postRepository;

    @Test
    void createComment_shouldSaveComment() {
        Post commentedPost = postRepository.findPostById(1L).orElseThrow();

        Comment comment = Comment.builder()
                .text("Test comment to post_1 new")
                .post(AggregateReference.to(1L))
                .build();

        Comment createdComment = commentRepository.save(comment);

        assertEquals("Test comment to post_1 new", createdComment.getText());
        assertEquals(1L, createdComment.getPost().getId());

        Optional<Comment> savedCommentOptional =
                commentRepository.findCommentById(createdComment.getId(), commentedPost.getId());

        assertTrue(savedCommentOptional.isPresent());

        Comment savedComment = savedCommentOptional.get();
        assertEquals(createdComment.getId(), savedComment.getId());
        assertEquals(createdComment.getText(), savedComment.getText());
        assertEquals(commentedPost.getId(), savedComment.getPost().getId());
    }

    @Test
    void updateComment_shouldUpdateComment() {
        Post commentedPost = postRepository.findPostById(1L).orElseThrow();

        Comment newComment = Comment.builder()
                .id(1L)
                .text("Test comment to post_1 updated")
                .post(AggregateReference.to(1L))
                .build();

        Comment updatedComment = commentRepository.save(newComment);

        assertEquals(1L, updatedComment.getId());
        assertEquals("Test comment to post_1 updated", updatedComment.getText());
        assertEquals(commentedPost.getId(), updatedComment.getPost().getId());

        Optional<Comment> savedCommentOptional = commentRepository.findCommentById(1L, 1L);

        assertTrue(savedCommentOptional.isPresent());
        assertEquals("Test comment to post_1 updated", savedCommentOptional.get().getText());
    }

    @Test
    void updateComment_shouldReturnEmpty_whenCommentDoesNotExist() {
        Comment newComment = Comment.builder()
                .id(999L)
                .text("Updated missing comment")
                .post(AggregateReference.to(1L))
                .build();

        assertThrows(DbActionExecutionException.class, () -> commentRepository.save(newComment));
    }

    @Test
    void getAllCommentsByPostId_shouldReturnComments() {
        List<Comment> comments = commentRepository.getAllCommentsByPostId(1L);

        assertNotNull(comments);
        assertEquals(2, comments.size());

        List<Long> commentIds = comments.stream()
                .map(Comment::getId)
                .sorted()
                .toList();

        List<String> commentTexts = comments.stream()
                .map(Comment::getText)
                .sorted()
                .toList();

        assertEquals(List.of(1L, 3L), commentIds);
        assertEquals(
                List.of("Another comment to post_1", "Test comment to post_1"),
                commentTexts
        );

        assertTrue(comments.stream().allMatch(comment -> comment.getPost().getId() == 1L));
    }

    @Test
    void getAllCommentsByPostId_shouldReturnEmptyList_whenPostHasNoComments() {
        jdbcTemplate.update(
                "INSERT INTO posts (title, text, likes_count) VALUES (?, ?, ?)",
                "Post without comments",
                "Some text",
                0
        );

        Long postId = jdbcTemplate.queryForObject(
                "SELECT id FROM posts WHERE title = ?",
                Long.class,
                "Post without comments"
        );

        List<Comment> comments = commentRepository.getAllCommentsByPostId(postId);

        assertNotNull(comments);
        assertTrue(comments.isEmpty());
    }

    @Test
    void findCommentById_shouldReturnComment() {
        Optional<Comment> foundCommentOptional = commentRepository.findCommentById(1L, 1L);

        assertTrue(foundCommentOptional.isPresent());

        Comment foundComment = foundCommentOptional.get();
        assertEquals(1L, foundComment.getId());
        assertEquals("Test comment to post_1", foundComment.getText());
        assertEquals(1L, foundComment.getPost().getId());
    }

    @Test
    void findCommentById_shouldReturnEmpty_whenCommentDoesNotExist() {
        Optional<Comment> foundCommentOptional = commentRepository.findCommentById(999L, 1L);

        assertTrue(foundCommentOptional.isEmpty());
    }

    @Test
    void findCommentById_shouldReturnEmpty_whenCommentBelongsToAnotherPost() {
        Optional<Comment> foundCommentOptional = commentRepository.findCommentById(2L, 1L);

        assertTrue(foundCommentOptional.isEmpty());
    }

    @Test
    void deleteComment_shouldDeleteComment() {
        Optional<Comment> commentBeforeDelete = commentRepository.findCommentById(1L, 1L);
        assertTrue(commentBeforeDelete.isPresent());

        commentRepository.deleteById(1L);

        Optional<Comment> commentAfterDelete = commentRepository.findCommentById(1L, 1L);

        assertTrue(commentAfterDelete.isEmpty());
    }

    @Test
    void deleteComment_shouldNotThrow_whenCommentDoesNotExist() {
        assertDoesNotThrow(() -> commentRepository.deleteById(999L));
    }
}