package ru.yandex.practicum.tags.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.yandex.practicum.config.TestDataSourceConfiguration;
import ru.yandex.practicum.posts.repository.PostRepository;
import ru.yandex.practicum.posts.repository.PostRepositoryImpl;
import ru.yandex.practicum.tags.model.Tag;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringJUnitConfig(
        classes = {TestDataSourceConfiguration.class, TagRepositoryImpl.class, PostRepositoryImpl.class}
)
@TestPropertySource(locations = "classpath:application-test.properties")
@Sql(scripts = "/sql/clear.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class TagRepositoryTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    TagRepository tagRepository;

    @Autowired
    PostRepository postRepository;

    private long postId1;
    private long postId2;

    @BeforeEach
    void setUp() {
        postId1 = insertPost("Post 1", "Text 1", 10);
        postId2 = insertPost("Post 2", "Text 2", 20);
    }

    @Test
    void saveTagsByPostId_shouldSaveNewNormalizedTagsAndCreateLinks() {
        List<Tag> savedTags = tagRepository.saveTagsByPostId(
                postId1,
                List.of(
                        Tag.builder().name(" Java ").build(),
                        Tag.builder().name("Spring").build(),
                        Tag.builder().name("JAVA").build()
                )
        );

        assertNotNull(savedTags);
        assertEquals(2, savedTags.size());

        Set<String> names = savedTags.stream()
                .map(Tag::getName)
                .collect(java.util.stream.Collectors.toSet());

        assertEquals(Set.of("java", "spring"), names);
        assertTrue(savedTags.stream().allMatch(tag -> tag.getId() != null));

        assertEquals(1, countTagsByName("java"));
        assertEquals(1, countTagsByName("spring"));
        assertEquals(2, countPostTagLinks(postId1));

        Set<String> postTagNames = findTagNamesByPostId(postId1);
        assertEquals(Set.of("java", "spring"), postTagNames);
    }

    @Test
    void saveTagsByPostId_shouldReuseExistingTagsWithoutDuplicates() {
        long existingTagId = insertTag("java");
        linkPostToTag(postId2, existingTagId);

        List<Tag> savedTags = tagRepository.saveTagsByPostId(
                postId1,
                List.of(
                        Tag.builder().name("java").build(),
                        Tag.builder().name(" JAVA ").build()
                )
        );

        assertNotNull(savedTags);
        assertEquals(1, savedTags.size());

        Tag savedTag = savedTags.get(0);
        assertEquals(existingTagId, savedTag.getId());
        assertEquals("java", savedTag.getName());

        assertEquals(1, countTagsByName("java"));
        assertEquals(1, countPostTagLinks(postId1));
        assertEquals(Set.of("java"), findTagNamesByPostId(postId1));
    }

    @Test
    void updateTagsByPostId_shouldReplaceOldLinks() {
        long javaId = insertTag("java");
        long springId = insertTag("spring");
        long sqlId = insertTag("sql");

        linkPostToTag(postId1, javaId);
        linkPostToTag(postId1, springId);
        linkPostToTag(postId2, javaId);

        List<Tag> updatedTags = tagRepository.updateTagsByPostId(
                postId1,
                List.of("sql")
        );

        assertNotNull(updatedTags);
        assertEquals(1, updatedTags.size());
        assertEquals("sql", updatedTags.get(0).getName());

        assertEquals(1, countPostTagLinks(postId1));
        assertEquals(Set.of("sql"), findTagNamesByPostId(postId1));

        assertEquals(1, countPostTagLinks(postId2));
        assertEquals(Set.of("java"), findTagNamesByPostId(postId2));

        assertEquals(1, countTagsByName("java"));
        assertEquals(1, countTagsByName("spring"));
        assertEquals(1, countTagsByName("sql"));
    }

    @Test
    void updateTagsByPostId_shouldReuseExistingTagsAndCreateMissingTags() {
        long javaId = insertTag("java");
        linkPostToTag(postId2, javaId);

        List<Tag> updatedTags = tagRepository.updateTagsByPostId(
                postId1,
                List.of(" java ", "Spring", "SPRING", " ")
        );

        assertNotNull(updatedTags);
        assertEquals(2, updatedTags.size());

        Set<String> names = updatedTags.stream()
                .map(Tag::getName)
                .collect(java.util.stream.Collectors.toSet());

        assertEquals(Set.of("java", "spring"), names);

        Tag javaTag = updatedTags.stream()
                .filter(tag -> tag.getName().equals("java"))
                .findFirst()
                .orElseThrow();

        assertEquals(javaId, javaTag.getId());

        assertEquals(1, countTagsByName("java"));
        assertEquals(1, countTagsByName("spring"));
        assertEquals(2, countPostTagLinks(postId1));
        assertEquals(Set.of("java", "spring"), findTagNamesByPostId(postId1));
    }

    @Test
    void updateTagsByPostId_shouldReturnEmptyListAndDeleteOldLinks_whenInputEmpty() {
        long javaId = insertTag("java");
        long springId = insertTag("spring");

        linkPostToTag(postId1, javaId);
        linkPostToTag(postId1, springId);

        List<Tag> updatedTags = tagRepository.updateTagsByPostId(postId1, List.of());

        assertNotNull(updatedTags);
        assertTrue(updatedTags.isEmpty());

        assertEquals(0, countPostTagLinks(postId1));
        assertTrue(findTagNamesByPostId(postId1).isEmpty());

        assertEquals(1, countTagsByName("java"));
        assertEquals(1, countTagsByName("spring"));
    }

    @Test
    void saveTagsByPostId_shouldReturnEmptyList_whenInputEmpty() {
        List<Tag> savedTags = tagRepository.saveTagsByPostId(postId1, List.of());

        assertNotNull(savedTags);
        assertTrue(savedTags.isEmpty());

        assertEquals(0, countPostTagLinks(postId1));
    }

    @Test
    void saveTagsByPostId_shouldIgnoreNullBlankAndDuplicateValues() {
        List<Tag> savedTags = tagRepository.saveTagsByPostId(
                postId1,
                List.of(
                        Tag.builder().name(null).build(),
                        Tag.builder().name(" ").build(),
                        Tag.builder().name("Java").build(),
                        Tag.builder().name(" java ").build()
                )
        );

        assertNotNull(savedTags);
        assertEquals(1, savedTags.size());
        assertEquals("java", savedTags.get(0).getName());

        assertEquals(1, countTagsByName("java"));
        assertEquals(1, countPostTagLinks(postId1));
        assertEquals(Set.of("java"), findTagNamesByPostId(postId1));
    }

    private long insertPost(String title, String text, int likesCount) {
        jdbcTemplate.update(
                "INSERT INTO posts (title, text, likes_count) VALUES (?, ?, ?)",
                title, text, likesCount
        );

        Long id = jdbcTemplate.queryForObject(
                "SELECT id FROM posts WHERE title = ?",
                Long.class,
                title
        );

        return id == null ? -1L : id;
    }

    private long insertTag(String name) {
        jdbcTemplate.update(
                "INSERT INTO tags (name) VALUES (?)",
                name
        );

        Long id = jdbcTemplate.queryForObject(
                "SELECT id FROM tags WHERE name = ? ORDER BY id DESC FETCH FIRST 1 ROWS ONLY",
                Long.class,
                name
        );

        return id == null ? -1L : id;
    }

    private void linkPostToTag(long postId, long tagId) {
        jdbcTemplate.update(
                "INSERT INTO posts_tags (post_id, tag_id) VALUES (?, ?)",
                postId, tagId
        );
    }

    private int countTagsByName(String tagName) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM tags WHERE lower(name) = ?",
                Integer.class,
                tagName.toLowerCase()
        );
        return count == null ? 0 : count;
    }

    private int countPostTagLinks(long postId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM posts_tags WHERE post_id = ?",
                Integer.class,
                postId
        );
        return count == null ? 0 : count;
    }

    private Set<String> findTagNamesByPostId(long postId) {
        return Set.copyOf(jdbcTemplate.query(
                """
                SELECT t.name
                FROM tags t
                JOIN posts_tags pt ON pt.tag_id = t.id
                WHERE pt.post_id = ?
                """,
                (rs, rowNum) -> rs.getString("name"),
                postId
        ));
    }
}