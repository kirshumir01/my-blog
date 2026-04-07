package ru.yandex.practicum.comments.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.yandex.practicum.comments.model.Comment;
import ru.yandex.practicum.config.TestDataSourceConfiguration;
import ru.yandex.practicum.posts.model.Post;
import ru.yandex.practicum.posts.repository.PostRepository;
import ru.yandex.practicum.posts.repository.PostRepositoryImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(
        classes = {TestDataSourceConfiguration.class, CommentRepositoryImpl.class, PostRepositoryImpl.class}
)
@TestPropertySource(locations = "classpath:application-test.properties")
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

        Comment comment = new Comment(
                null,
                "Test comment to post_1 new",
                commentedPost
        );

        Optional<Comment> createdCommentOptional = commentRepository.createComment(comment);

        assertTrue(createdCommentOptional.isPresent());

        Comment createdComment = createdCommentOptional.get();
        assertNotNull(createdComment.getId());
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

        Comment newComment = new Comment(
                1L,
                "Test comment to post_1 updated",
                commentedPost
        );

        Optional<Comment> updatedCommentOptional = commentRepository.updateComment(newComment);

        assertTrue(updatedCommentOptional.isPresent());

        Comment updatedComment = updatedCommentOptional.get();
        assertEquals(1L, updatedComment.getId());
        assertEquals("Test comment to post_1 updated", updatedComment.getText());
        assertEquals(commentedPost.getId(), updatedComment.getPost().getId());

        Optional<Comment> savedCommentOptional = commentRepository.findCommentById(1L, 1L);

        assertTrue(savedCommentOptional.isPresent());
        assertEquals("Test comment to post_1 updated", savedCommentOptional.get().getText());
    }

    @Test
    void updateComment_shouldReturnEmpty_whenCommentDoesNotExist() {
        Post commentedPost = postRepository.findPostById(1L).orElseThrow();

        Comment newComment = new Comment(
                999L,
                "Updated missing comment",
                commentedPost
        );

        Optional<Comment> updatedCommentOptional = commentRepository.updateComment(newComment);

        assertTrue(updatedCommentOptional.isEmpty());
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

        commentRepository.deleteComment(1L);

        Optional<Comment> commentAfterDelete = commentRepository.findCommentById(1L, 1L);

        assertTrue(commentAfterDelete.isEmpty());
    }

    @Test
    void deleteComment_shouldNotThrow_whenCommentDoesNotExist() {
        assertDoesNotThrow(() -> commentRepository.deleteComment(999L));
    }
}