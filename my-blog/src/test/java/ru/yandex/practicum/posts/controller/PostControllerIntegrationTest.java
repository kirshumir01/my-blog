package ru.yandex.practicum.posts.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;
import ru.yandex.practicum.config.TestDataSourceConfiguration;
import ru.yandex.practicum.config.TestWebConfiguration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@ActiveProfiles("test")
@SpringJUnitConfig(classes = {
        TestDataSourceConfiguration.class,
        TestWebConfiguration.class
})
@WebAppConfiguration
@TestPropertySource(locations = "classpath:application-test.properties")
@Sql(scripts = "/sql/clear.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class PostControllerIntegrationTest {

    @Autowired
    private WebApplicationContext wac;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mvc;

    final int MAX_POST_TEXT_LENGTH = 256;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(wac).build();
    }

    @Test
    void testDatabaseConnection() throws SQLException {
        DataSource dataSource = wac.getBean(DataSource.class);
        try (Connection conn = dataSource.getConnection()) {
            assertNotNull(conn);
            assertEquals("H2", conn.getMetaData().getDatabaseProductName());
        }
    }

    @Test
    void createPost_acceptsJson_andPersists() throws Exception {
        String json = """
                {
                  "title": "Test post_3 title",
                  "text": "Test post_3 context",
                  "tags": ["tag1", "tag3"]
                }
                """;

        MvcResult result = mvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test post_3 title"))
                .andExpect(jsonPath("$.text").value("Test post_3 context"))
                .andExpect(jsonPath("$.tags[0]").value("tag1"))
                .andExpect(jsonPath("$.tags[1]").value("tag3"))
                .andExpect(jsonPath("$.likesCount").value(0))
                .andExpect(jsonPath("$.commentsCount").value(0))
                .andReturn();

        String responseContent = result.getResponse().getContentAsString();
        Map<String, Object> responseMap = new ObjectMapper().readValue(responseContent, Map.class);
        Long postId = ((Number) responseMap.get("id")).longValue();

        mvc.perform(get("/api/posts/{postId}", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(postId))
                .andExpect(jsonPath("$.title").value("Test post_3 title"))
                .andExpect(jsonPath("$.text").value("Test post_3 context"))
                .andExpect(jsonPath("$.tags[0]").value("tag1"))
                .andExpect(jsonPath("$.tags[1]").value("tag3"))
                .andExpect(jsonPath("$.likesCount").value(0))
                .andExpect(jsonPath("$.commentsCount").value(0));
    }

    @Test
    void createPost_acceptsJson_tooLargeText() throws Exception {
        String longText = "A".repeat(300);

        String json = String.format("""
            {
              "title": "Test post_3 title",
              "text": "%s",
              "tags": ["tag1", "tag3"]
            }
            """, longText);

        mvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.description")
                        .value(String.format("Post text exceeds maximum length of %d characters. " +
                                "Current post's text length is %d characters.",
                                MAX_POST_TEXT_LENGTH,
                                longText.length())));
    }

    @Test
    void updatePostById_acceptsJson_andPersists() throws Exception {
        String json = """
                {"id":2,
                "title": "Test post_2 title updated",
                "text": "Test post_2 context updated",
                "tags": ["tag1", "tag4"]
                }
                """;

        mvc.perform(put("/api/posts/{postId}", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.title").value("Test post_2 title updated"))
                .andExpect(jsonPath("$.text").value("Test post_2 context updated"))
                .andExpect(jsonPath("$.tags[0]").value("tag1"))
                .andExpect(jsonPath("$.tags[1]").value("tag4"));
    }

    @Test
    void findPostsByTagsAndTitle_returnsJsonArray() throws Exception {
        UriComponents uri = UriComponentsBuilder
                .fromPath("/api/posts")
                .queryParam("search", "test post #tag1")
                .queryParam("pageNumber", 0)
                .queryParam("pageSize", 5)
                .build();

        mvc.perform(get(uri.toUri()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.posts", hasSize(2)))

                .andExpect(jsonPath("$.posts[0].title").value("Test post_1 title"))
                .andExpect(jsonPath("$.posts[1].title").value("Test post_2 title"))

                .andExpect(jsonPath("$.posts[0].tags", hasSize(1)))
                .andExpect(jsonPath("$.posts[0].tags", contains("tag1")))

                .andExpect(jsonPath("$.posts[1].tags", hasSize(3)))
                .andExpect(jsonPath("$.posts[1].tags", containsInAnyOrder("tag1", "tag2", "tag3")))

                .andExpect(jsonPath("$.posts[0].commentsCount").value(2))
                .andExpect(jsonPath("$.posts[1].commentsCount").value(1));
    }

    @Test
    void findPostsByTagsAndTitle_withTooLargeText_mustBeTrimmed() throws Exception {
        String longText1 = "A".repeat(129);
        String normalText2 = "B".repeat(127);

        assertThat(longText1.length(), greaterThan(128));
        assertThat(normalText2.length(), lessThanOrEqualTo(128));

        createPost("Test post_3 title", longText1, List.of("tag4"));
        createPost("Test post_4 title", normalText2, List.of("tag4"));

        UriComponents uri = UriComponentsBuilder
                .fromPath("/api/posts")
                .queryParam("search", "test post #tag4")
                .queryParam("pageNumber", 0)
                .queryParam("pageSize", 5)
                .build();

        mvc.perform(get(uri.toUri()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.posts", hasSize(2)))

                .andExpect(jsonPath("$.posts[0].title").value("Test post_3 title"))
                .andExpect(jsonPath("$.posts[0].text", endsWith("...")))
                .andExpect(jsonPath("$.posts[0].text", hasLength(131)))
                .andExpect(jsonPath("$.posts[0].tags[0]").value("tag4"))
                .andExpect(jsonPath("$.posts[0].commentsCount").value(0))
                .andExpect(jsonPath("$.posts[0].likesCount").value(0))

                .andExpect(jsonPath("$.posts[1].title").value("Test post_4 title"))
                .andExpect(jsonPath("$.posts[1].text").value(normalText2))
                .andExpect(jsonPath("$.posts[1].text", hasLength(127)))
                .andExpect(jsonPath("$.posts[1].tags[0]").value("tag4"))
                .andExpect(jsonPath("$.posts[1].commentsCount").value(0))
                .andExpect(jsonPath("$.posts[1].likesCount").value(0))

                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.lastPage").value(0));
    }

    @Test
    void findPostsByTagsAndTitle_withShortText_doesNotTrim() throws Exception {
        String shortText = "Short text that should not be trimmed.";

        assertThat(shortText.length(), lessThanOrEqualTo(128));

        createPost("Test post_5 title", shortText, List.of("tag5"));

        UriComponents uri = UriComponentsBuilder
                .fromPath("/api/posts")
                .queryParam("search", "test post #tag5")
                .queryParam("pageNumber", 0)
                .queryParam("pageSize", 5)
                .build();

        mvc.perform(get(uri.toUri()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts", hasSize(1)))
                .andExpect(jsonPath("$.posts[0].text").value(shortText))
                .andExpect(jsonPath("$.posts[0].text").value(not(endsWith("..."))));
    }

    @Test
    void findPostsByTagsOnly_returnsJsonArray() throws Exception {
        UriComponents uri = UriComponentsBuilder
                .fromPath("/api/posts")
                .queryParam("search", "#tag1")
                .queryParam("pageNumber", 0)
                .queryParam("pageSize", 5)
                .build();

        mvc.perform(get(uri.toUri()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.posts", hasSize(2)))
                .andExpect(jsonPath("$.posts[0].title").value("Test post_1 title"))
                .andExpect(jsonPath("$.posts[1].title").value("Test post_2 title"))
                .andExpect(jsonPath("$.posts[0].tags[0]").value("tag1"))
                .andExpect(jsonPath("$.posts[1].tags[0]").value("tag1"))
                .andExpect(jsonPath("$.posts[1].tags[1]").value("tag2"))
                .andExpect(jsonPath("$.posts[1].tags[2]").value("tag3"))
                .andExpect(jsonPath("$.posts[0].commentsCount").value(2))
                .andExpect(jsonPath("$.posts[1].commentsCount").value(1))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.lastPage").value(0));
    }

    @Test
    void findPostsByTitleOnly_returnsJsonArray() throws Exception {
        UriComponents uri = UriComponentsBuilder
                .fromPath("/api/posts")
                .queryParam("search", "test post 1")
                .queryParam("pageNumber", 0)
                .queryParam("pageSize", 5)
                .build();

        mvc.perform(get(uri.toUri()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.posts", hasSize(1)))
                .andExpect(jsonPath("$.posts[0].title").value("Test post_1 title"))
                .andExpect(jsonPath("$.posts[0].tags[0]").value("tag1"))
                .andExpect(jsonPath("$.posts[0].commentsCount").value(2))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.lastPage").value(0));
    }

    @Test
    void findPostById_returnsJson() throws Exception {
        long postId = 2;

        mvc.perform(get("/api/posts/{postId}", postId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.title").value("Test post_2 title"))
                .andExpect(jsonPath("$.text").value("Test post_2 context"))
                .andExpect(jsonPath("$.likesCount").value(364))
                .andExpect(jsonPath("$.tags[0]").value("tag1"))
                .andExpect(jsonPath("$.tags[1]").value("tag2"))
                .andExpect(jsonPath("$.tags[2]").value("tag3"))
                .andExpect(jsonPath("$.commentsCount").value(1));
    }

    @Test
    void deletePostById_noContent() throws Exception {
        long postId = 2;

        mvc.perform(delete("/api/posts/" + postId))
                .andDo(print())
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteNonExistingPost_returnsNotFound() throws Exception {
        mvc.perform(delete("/api/posts/{postId}", 9999L))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteAlreadyDeletedPost_returnsNotFound() throws Exception {
        long postId = 2;

        mvc.perform(delete("/api/posts/" + postId))
                .andExpect(status().isNoContent());

        mvc.perform(delete("/api/posts/" + postId))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void addLikeToPost_isOk() throws Exception {
        long postId = 1;
        int likesCount = 159;

        mvc.perform(post("/api/posts/" + postId + "/likes")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(postId))
                .andExpect(jsonPath("$.title").value("Test post_1 title"))
                .andExpect(jsonPath("$.likesCount").value(likesCount + 1));
    }

    @Test
    void updatePostImage_success() throws Exception {
        byte[] originalImage = new byte[]{19, 31, 22, 99};
        byte[] updatedImage = new byte[]{99, 88, 77, 66};

        MockMultipartFile originalFile = new MockMultipartFile(
                "image", "original.jpg", "image/jpeg", originalImage);

        MockMultipartFile updatedFile = new MockMultipartFile(
                "image", "updated.jpg", "image/jpeg", updatedImage);

        mvc.perform(multipart("/api/posts/{postId}/image", 1L)
                        .file(originalFile)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andDo(print())
                .andExpect(status().isOk());

        mvc.perform(get("/api/posts/{postId}/image", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().bytes(originalImage));

        mvc.perform(multipart("/api/posts/{postId}/image", 1L)
                        .file(updatedFile)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andDo(print())
                .andExpect(status().isOk());

        mvc.perform(get("/api/posts/{postId}/image", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().bytes(updatedImage));
    }

    @Test
    void updatePostImage_invalidFileType() throws Exception {
        byte[] textData = "This is not an image".getBytes();
        MockMultipartFile file = new MockMultipartFile(
                "image", "file.txt", "text/plain", textData);

        mvc.perform(multipart("/api/posts/{postId}/image", 1L)
                        .file(file)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Unsupported file format"));
    }

    @Test
    void updatePostImage_postNotFound() throws Exception {
        byte[] imageData = new byte[]{1, 2, 3, 4};
        MockMultipartFile file = new MockMultipartFile("image", "image.jpg", "image/jpeg", imageData);

        mvc.perform(multipart("/api/posts/{postId}/image", 9999L)
                        .file(file)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Resource not found"))
                .andExpect(jsonPath("$.description")
                        .value("Post not found by id = 9999"));
    }

    @Test
    void updatePostImage_emptyFile() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile("image", "", "image/jpeg", new byte[0]);

        mvc.perform(multipart("/api/posts/{postId}/image", 1L)
                        .file(emptyFile)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getImageByPostId() throws Exception {
        byte[] expectedImage = {20, 32, 23, 100};

        mvc.perform(get("/api/posts/{postId}/image", 2L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().bytes(expectedImage));
    }

    @Test
    void createCommentByPostId_acceptsJson_andPersists() throws Exception {
        String json = """
        {
          "text": "New test comment to post_1"
        }
        """;

        mvc.perform(post("/api/posts/{postId}/comments", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value("New test comment to post_1"));
    }

    @Test
    void createComment_postNotFound() throws Exception {
        String json = """
            {
              "text": "New test comment to post_9999"
            }
            """;

        mvc.perform(post("/api/posts/{postId}/comments", 9999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateCommentById_acceptsJson_andPersists() throws Exception {
        String updateJson = """
            {
              "text": "Test comment to post_1 updated"
            }
            """;

        mvc.perform(put("/api/posts/{postId}/comments/{commentId}", 1L, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.text").value("Test comment to post_1 updated"));

        mvc.perform(get("/api/posts/{postId}/comments/{commentId}", 1L, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.text").value("Test comment to post_1 updated"));
    }

    @Test
    void getAllCommentsByPostId_returnsJsonArray() throws Exception {
        mvc.perform(get("/api/posts/{postId}/comments", 1L))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].id").exists())
                .andExpect(jsonPath("$.[?(@.text == 'Test comment to post_1')]").exists())
                .andExpect(jsonPath("$.[?(@.text == 'Another comment to post_1')]").exists())
                .andExpect(jsonPath("$[?(@.id == 1)].text").value("Test comment to post_1"))
                .andExpect(jsonPath("$[?(@.id == 3)].text").value("Another comment to post_1"));
    }

    @Test
    void getCommentById_returnsJson() throws Exception {
        mvc.perform(get("/api/posts/{postId}/comments/{commentId}", 1L, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.text").value("Test comment to post_1"));
    }

    @Test
    void deleteCommentById_noContent() throws Exception {
        mvc.perform(delete("/api/posts/{postId}/comments/1", 1L, 1L))
                .andDo(print())
                .andExpect(status().isNoContent());
    }

    private void createPost(String title, String text, List<String> tags) throws Exception {
        String json = String.format("""
        {
          "title": "%s",
          "text": "%s",
          "tags": %s
        }
        """, title, text, new ObjectMapper().writeValueAsString(tags));

        mvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andDo(print())
                .andExpect(status().isCreated())
                .andReturn();
    }
}