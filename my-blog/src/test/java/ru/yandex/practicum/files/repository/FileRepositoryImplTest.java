package ru.yandex.practicum.files.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.yandex.practicum.config.TestDataSourceConfiguration;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(
        classes = {TestDataSourceConfiguration.class, FileRepositoryImpl.class}
)
@TestPropertySource(locations = "classpath:application-test.properties")
@Sql(scripts = "/sql/clear.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class FileRepositoryTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    FileRepository fileRepository;

    @Test
    void getImage_shouldReturnImageByPostId() {
        byte[] image = fileRepository.getImage(1L);

        assertNotNull(image);
        assertArrayEquals(new byte[]{19, 31, 22, 99}, image);
    }

    @Test
    void updateImage_shouldUpdateExistingImage() {
        byte[] newImage = {1, 2, 3, 4};

        fileRepository.updateImage(1L, newImage);

        byte[] updatedImage = fileRepository.getImage(1L);

        assertNotNull(updatedImage);
        assertArrayEquals(newImage, updatedImage);

        Integer imagesCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM images WHERE post_id = 1",
                Integer.class
        );
        assertEquals(1, imagesCount);
    }

    @Test
    void updateImage_shouldInsertImage_whenImageDoesNotExist() {
        jdbcTemplate.execute("""
                INSERT INTO posts (title, text, likes_count) VALUES
                ('Test post_3 title', 'Test post_3 context', 0)
                """);

        Long postId3 = jdbcTemplate.queryForObject(
                "SELECT id FROM posts WHERE title = 'Test post_3 title'",
                Long.class
        );

        byte[] newImage = {9, 8, 7, 6};

        fileRepository.updateImage(postId3, newImage);

        byte[] savedImage = fileRepository.getImage(postId3);

        assertNotNull(savedImage);
        assertArrayEquals(newImage, savedImage);

        Integer imagesCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM images WHERE post_id = ?",
                Integer.class,
                postId3
        );
        assertEquals(1, imagesCount);
    }

    @Test
    void getImage_shouldThrowException_whenImageDoesNotExist() {
        jdbcTemplate.execute("""
                INSERT INTO posts (title, text, likes_count) VALUES
                ('Test post_4 title', 'Test post_4 context', 0)
                """);

        Long postId4 = jdbcTemplate.queryForObject(
                "SELECT id FROM posts WHERE title = 'Test post_4 title'",
                Long.class
        );

        assertThrows(
                EmptyResultDataAccessException.class,
                () -> fileRepository.getImage(postId4)
        );
    }
}