package ru.yandex.practicum.files.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import ru.yandex.practicum.files.model.Image;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@DataJdbcTest
@Sql(scripts = "/sql/clear.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class FileRepositoryTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    FileRepository fileRepository;

    @Test
    void findByPostId_shouldReturnImageByPostId() {
        Optional<Image> image = fileRepository.findByPostId(1L);

        assertTrue(image.isPresent());
        assertArrayEquals(new byte[]{19, 31, 22, 99}, image.get().getImage());
        assertEquals(1L, image.get().getPostId());
    }

    @Test
    void findByPostId_shouldReturnEmpty_whenImageDoesNotExist() {
        jdbcTemplate.execute("""
                INSERT INTO posts (title, text, likes_count)
                VALUES ('Test post_4 title', 'Test post_4 context', 0)
                """);

        Long postId = jdbcTemplate.queryForObject(
                "SELECT id FROM posts WHERE title = 'Test post_4 title'",
                Long.class
        );

        Optional<Image> image = fileRepository.findByPostId(postId);

        assertTrue(image.isEmpty());
    }

    @Test
    void save_shouldUpdateExistingImage() {
        Image existingImage = fileRepository.findByPostId(1L).orElseThrow();
        byte[] newImage = {1, 2, 3, 4};

        existingImage.setImage(newImage);
        fileRepository.save(existingImage);

        Optional<Image> updatedImage = fileRepository.findByPostId(1L);

        assertTrue(updatedImage.isPresent());
        assertArrayEquals(newImage, updatedImage.get().getImage());

        Integer imagesCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM images WHERE post_id = 1",
                Integer.class
        );
        assertEquals(1, imagesCount);
    }

    @Test
    void save_shouldInsertImage_whenImageDoesNotExist() {
        jdbcTemplate.execute("""
                INSERT INTO posts (title, text, likes_count)
                VALUES ('Test post_3 title', 'Test post_3 context', 0)
                """);

        Long postId = jdbcTemplate.queryForObject(
                "SELECT id FROM posts WHERE title = 'Test post_3 title'",
                Long.class
        );

        byte[] newImage = {9, 8, 7, 6};

        Image image = Image.builder()
                .postId(postId)
                .image(newImage)
                .build();

        fileRepository.save(image);

        Optional<Image> savedImage = fileRepository.findByPostId(postId);

        assertTrue(savedImage.isPresent());
        assertArrayEquals(newImage, savedImage.get().getImage());
        assertEquals(postId, savedImage.get().getPostId());

        Integer imagesCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM images WHERE post_id = ?",
                Integer.class,
                postId
        );
        assertEquals(1, imagesCount);
    }
}