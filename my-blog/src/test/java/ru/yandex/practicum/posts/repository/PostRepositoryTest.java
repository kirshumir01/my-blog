package ru.yandex.practicum.posts.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.yandex.practicum.config.TestDataSourceConfiguration;
import ru.yandex.practicum.posts.model.Post;
import ru.yandex.practicum.tags.model.Tag;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(
        classes = {TestDataSourceConfiguration.class, PostRepositoryImpl.class}
)
@TestPropertySource(locations = "classpath:application-test.properties")
@Sql(scripts = "/sql/clear.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class PostRepositoryTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    PostRepository postRepository;

    @Test
    void createPost_shouldSavePost() {
        Post post = new Post(
                null,
                "Test post_3 title",
                "Test post_3 context",
                null,
                null,
                null
        );

        Optional<Post> createdPostOptional = postRepository.createPost(post);

        assertTrue(createdPostOptional.isPresent());

        Post createdPost = createdPostOptional.get();
        Optional<Post> savedPostOptional = postRepository.findPostById(createdPost.getId());

        assertTrue(savedPostOptional.isPresent());

        Post savedPost = savedPostOptional.get();
        assertEquals(createdPost.getId(), savedPost.getId());
        assertEquals("Test post_3 title", savedPost.getTitle());
        assertEquals("Test post_3 context", savedPost.getText());
        assertEquals(0, savedPost.getLikesCount());
        assertEquals(0, savedPost.getCommentsCount());
        assertNotNull(savedPost.getTags());
        assertTrue(savedPost.getTags().isEmpty());
    }

    @Test
    void updatePostById_shouldUpdateExistingPost() {
        Post newPost = new Post(
                1L,
                "Test post_1 title updated",
                "Test post_1 context updated",
                null,
                null,
                null
        );

        Optional<Post> updatedPostOptional = postRepository.updatePostById(newPost);

        assertTrue(updatedPostOptional.isPresent());

        Post updatedPost = updatedPostOptional.get();
        assertEquals(1L, updatedPost.getId());
        assertEquals("Test post_1 title updated", updatedPost.getTitle());
        assertEquals("Test post_1 context updated", updatedPost.getText());
        assertEquals(159, updatedPost.getLikesCount());
        assertEquals(2, updatedPost.getCommentsCount());
    }

    @Test
    void updatePostById_shouldReturnEmpty_whenPostDoesNotExist() {
        Post newPost = new Post(
                999L,
                "Updated title",
                "Updated text",
                null,
                null,
                null
        );

        Optional<Post> updatedPostOptional = postRepository.updatePostById(newPost);

        assertTrue(updatedPostOptional.isEmpty());
    }

    @Test
    void findPostsByTitleAndTags_shouldReturnMatchingPosts() {
        List<Post> foundPosts = postRepository.findPostsByTitleAndTags(
                "post_2",
                List.of("tag1", "tag3"),
                0,
                10
        );

        assertNotNull(foundPosts);
        assertEquals(1, foundPosts.size());

        Post foundPost = foundPosts.get(0);
        assertEquals(2L, foundPost.getId());
        assertEquals("Test post_2 title", foundPost.getTitle());
        assertEquals("Test post_2 context", foundPost.getText());
        assertEquals(364, foundPost.getLikesCount());
        assertEquals(1, foundPost.getCommentsCount());
        assertEquals(3, foundPost.getTags().size());
    }

    @Test
    void findPostsByTitleWithoutTags_shouldReturnMatchingPosts() {
        List<Post> foundPosts = postRepository.findPostsByTitleWithoutTags(
                "post_1 title",
                0,
                10
        );

        assertNotNull(foundPosts);
        assertEquals(1, foundPosts.size());

        Post foundPost = foundPosts.get(0);
        assertEquals(1L, foundPost.getId());
        assertEquals("Test post_1 title", foundPost.getTitle());
        assertEquals("Test post_1 context", foundPost.getText());
        assertEquals(159, foundPost.getLikesCount());
        assertEquals(2, foundPost.getCommentsCount());
        assertEquals(1, foundPost.getTags().size());
    }

    @Test
    void findPostsByTags_shouldReturnMatchingPosts() {
        List<Post> foundPosts = postRepository.findPostsByTags(
                List.of("tag2"),
                0,
                10
        );

        assertNotNull(foundPosts);
        assertEquals(1, foundPosts.size());

        Post foundPost = foundPosts.get(0);
        assertEquals(2L, foundPost.getId());
        assertEquals("Test post_2 title", foundPost.getTitle());
        assertEquals("Test post_2 context", foundPost.getText());
        assertEquals(364, foundPost.getLikesCount());
        assertEquals(1, foundPost.getCommentsCount());
        assertEquals(3, foundPost.getTags().size());
    }

    @Test
    void findPostsByTitleAndTags_shouldReturnEmptyList_whenNothingFound() {
        List<Post> foundPosts = postRepository.findPostsByTitleAndTags(
                "missing_title",
                List.of("missing_tag"),
                0,
                10
        );

        assertNotNull(foundPosts);
        assertTrue(foundPosts.isEmpty());
    }

    @Test
    void findPostById_shouldReturnPostWithTagsAndCommentsCount() {
        Optional<Post> foundPostOptional = postRepository.findPostById(1L);

        assertTrue(foundPostOptional.isPresent());

        Post foundPost = foundPostOptional.get();
        assertEquals(1L, foundPost.getId());
        assertEquals("Test post_1 title", foundPost.getTitle());
        assertEquals("Test post_1 context", foundPost.getText());
        assertEquals(159, foundPost.getLikesCount());
        assertEquals(2, foundPost.getCommentsCount());
        assertEquals(1, foundPost.getTags().size());

        List<String> tagNames = foundPost.getTags().stream()
                .map(Tag::getName)
                .toList();

        assertTrue(tagNames.contains("tag1"));
    }

    @Test
    void findPostById_shouldReturnEmpty_whenPostDoesNotExist() {
        Optional<Post> foundPostOptional = postRepository.findPostById(999L);

        assertTrue(foundPostOptional.isEmpty());
    }

    @Test
    void deletePostById_shouldDeleteExistingPost() {
        int deletedRows = postRepository.deletePostById(1L);

        assertEquals(1, deletedRows);
        assertTrue(postRepository.findPostById(1L).isEmpty());
    }

    @Test
    void deletePostById_shouldReturnZero_whenPostDoesNotExist() {
        int deletedRows = postRepository.deletePostById(999L);

        assertEquals(0, deletedRows);
    }

    @Test
    void addLikeToPost_shouldIncrementLikesCount() {
        Post beforeLike = postRepository.findPostById(1L).orElseThrow();

        Optional<Post> likedPostOptional = postRepository.addLikeToPost(1L);

        assertTrue(likedPostOptional.isPresent());

        Post likedPost = likedPostOptional.get();
        assertEquals(beforeLike.getLikesCount() + 1, likedPost.getLikesCount());
    }

    @Test
    void addLikeToPost_shouldReturnEmpty_whenPostDoesNotExist() {
        Optional<Post> likedPostOptional = postRepository.addLikeToPost(999L);

        assertTrue(likedPostOptional.isEmpty());
    }

    @Test
    void countPostsByTitleAndTags_shouldReturnCorrectCount() {
        long count = postRepository.countPostsByTitleAndTags(
                "post_2",
                List.of("tag1", "tag3")
        );

        assertEquals(1, count);
    }

    @Test
    void countPostsByTitleWithoutTags_shouldReturnCorrectCount() {
        long count = postRepository.countPostsByTitleWithoutTags("post_1");

        assertEquals(1, count);
    }

    @Test
    void countPostsByTags_shouldReturnCorrectCount() {
        long count = postRepository.countPostsByTags(List.of("tag1"));

        assertEquals(2, count);
    }
}