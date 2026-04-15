package ru.yandex.practicum.posts.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.comments.dto.CommentCreateDto;
import ru.yandex.practicum.comments.dto.CommentDto;
import ru.yandex.practicum.comments.dto.CommentUpdateDto;
import ru.yandex.practicum.comments.service.CommentService;
import ru.yandex.practicum.files.service.FileService;
import ru.yandex.practicum.posts.dto.PagedPostsResponse;
import ru.yandex.practicum.posts.dto.PostCreateDto;
import ru.yandex.practicum.posts.dto.PostDto;
import ru.yandex.practicum.posts.dto.PostPreviewDto;
import ru.yandex.practicum.posts.service.PostService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PostController.class)
public class PostControllerMockTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PostService postService;

    @MockitoBean
    private FileService fileService;

    @MockitoBean
    private CommentService commentService;

    @Test
    @DisplayName("POST /api/posts -> 201 Created")
    void createPost_shouldReturnCreatedPost() throws Exception {
        PostCreateDto request = PostCreateDto.builder()
                .title("New post title")
                .text("New post text")
                .tags(List.of("tag1", "tag2"))
                .build();

        PostDto response = PostDto.builder()
                .id(3L)
                .title("New post title")
                .text("New post text")
                .tags(List.of("tag1", "tag2"))
                .likesCount(0)
                .commentsCount(0)
                .build();

        given(postService.createPost(any(PostCreateDto.class))).willReturn(response);

        mvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.title").value("New post title"))
                .andExpect(jsonPath("$.text").value("New post text"))
                .andExpect(jsonPath("$.tags[0]").value("tag1"))
                .andExpect(jsonPath("$.tags[1]").value("tag2"))
                .andExpect(jsonPath("$.likesCount").value(0))
                .andExpect(jsonPath("$.commentsCount").value(0));

        then(postService).should().createPost(any(PostCreateDto.class));
    }

    @Test
    @DisplayName("POST /api/posts -> 400 Bad Request when title is blank")
    void createPost_shouldReturnBadRequest_whenTitleIsBlank() throws Exception {
        PostCreateDto request = PostCreateDto.builder()
                .title(" ")
                .text("Valid text")
                .tags(List.of("tag1"))
                .build();

        mvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        then(postService).should(never()).createPost(any(PostCreateDto.class));
    }

    @Test
    @DisplayName("POST /api/posts -> 400 Bad Request when text is too long")
    void createPost_shouldReturnBadRequest_whenTextTooLarge() throws Exception {
        String longText = "A".repeat(300);

        PostCreateDto request = PostCreateDto.builder()
                .title("Valid title")
                .text(longText)
                .tags(List.of("tag1"))
                .build();

        mvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        then(postService).should(never()).createPost(any(PostCreateDto.class));
    }

    @Test
    @DisplayName("GET /api/posts?search=... -> 200 OK")
    void findPostsBySearchText_shouldReturnPagedPostsResponse() throws Exception {
        PagedPostsResponse response = PagedPostsResponse.builder()
                .posts(List.of(
                        PostPreviewDto.builder()
                                .id(1L)
                                .title("Test post_1 title")
                                .text("Test post_1 context")
                                .tags(List.of("tag1"))
                                .likesCount(159)
                                .commentsCount(2)
                                .build(),
                        PostPreviewDto.builder()
                                .id(2L)
                                .title("Test post_2 title")
                                .text("Test post_2 context")
                                .tags(List.of("tag1", "tag2", "tag3"))
                                .likesCount(364)
                                .commentsCount(1)
                                .build()
                ))
                .hasPrev(false)
                .hasNext(false)
                .lastPage(1)
                .build();

        given(postService.findPostsBySearchText("Test post", 0, 10)).willReturn(response);

        mvc.perform(get("/api/posts")
                        .param("search", "Test post")
                        .param("pageNumber", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts.length()").value(2))
                .andExpect(jsonPath("$.posts[0].id").value(1L))
                .andExpect(jsonPath("$.posts[0].title").value("Test post_1 title"))
                .andExpect(jsonPath("$.posts[0].likesCount").value(159))
                .andExpect(jsonPath("$.posts[0].commentsCount").value(2))
                .andExpect(jsonPath("$.posts[1].id").value(2L))
                .andExpect(jsonPath("$.posts[1].title").value("Test post_2 title"))
                .andExpect(jsonPath("$.posts[1].likesCount").value(364))
                .andExpect(jsonPath("$.posts[1].commentsCount").value(1))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.lastPage").value(1));

        then(postService).should().findPostsBySearchText("Test post", 0, 10);
    }

    @Test
    @DisplayName("GET /api/posts?search=... -> 200 OK with empty result")
    void findPostsBySearchText_shouldReturnEmptyPage() throws Exception {
        PagedPostsResponse response = PagedPostsResponse.builder()
                .posts(List.of())
                .hasPrev(false)
                .hasNext(false)
                .lastPage(0)
                .build();

        given(postService.findPostsBySearchText("missing", 0, 10)).willReturn(response);

        mvc.perform(get("/api/posts")
                        .param("search", "missing")
                        .param("pageNumber", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.posts.length()").value(0))
                .andExpect(jsonPath("$.hasPrev").value(false))
                .andExpect(jsonPath("$.hasNext").value(false))
                .andExpect(jsonPath("$.lastPage").value(0));

        then(postService).should().findPostsBySearchText("missing", 0, 10);
    }

    @Test
    @DisplayName("GET /api/posts/{postId} -> 200 OK")
    void findPostById_shouldReturnPost() throws Exception {
        PostDto response = PostDto.builder()
                .id(1L)
                .title("Test post_1 title")
                .text("Test post_1 context")
                .tags(List.of("tag1"))
                .likesCount(159)
                .commentsCount(2)
                .build();

        given(postService.findPostById(1L)).willReturn(response);

        mvc.perform(get("/api/posts/{postId}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Test post_1 title"))
                .andExpect(jsonPath("$.text").value("Test post_1 context"))
                .andExpect(jsonPath("$.tags[0]").value("tag1"))
                .andExpect(jsonPath("$.likesCount").value(159))
                .andExpect(jsonPath("$.commentsCount").value(2));

        then(postService).should().findPostById(1L);
    }

    @Test
    @DisplayName("GET /api/posts/{postId} -> 404 Not Found")
    void findPostById_shouldReturnNotFound() throws Exception {
        given(postService.findPostById(999L))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        mvc.perform(get("/api/posts/{postId}", 999L))
                .andExpect(status().isNotFound());

        then(postService).should().findPostById(999L);
    }

    @Test
    @DisplayName("DELETE /api/posts/{postId} -> 204 No Content")
    void deletePostById_shouldReturnNoContent() throws Exception {
        mvc.perform(delete("/api/posts/{postId}", 2L))
                .andExpect(status().isNoContent());

        then(postService).should().deletePostById(2L);
    }

    @Test
    @DisplayName("DELETE /api/posts/{postId} -> 404 Not Found")
    void deletePostById_shouldReturnNotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"))
                .when(postService).deletePostById(999L);

        mvc.perform(delete("/api/posts/{postId}", 999L))
                .andExpect(status().isNotFound());

        then(postService).should().deletePostById(999L);
    }

    @Test
    @DisplayName("POST /api/posts/{postId}/likes -> 200 OK")
    void addLikeToPost_shouldReturnUpdatedPost() throws Exception {
        PostDto response = PostDto.builder()
                .id(1L)
                .title("Test post_1 title")
                .text("Test post_1 context")
                .tags(List.of("tag1"))
                .likesCount(160)
                .commentsCount(2)
                .build();

        given(postService.addLikeToPost(1L)).willReturn(response);

        mvc.perform(post("/api/posts/{postId}/likes", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.likesCount").value(160));

        then(postService).should().addLikeToPost(1L);
    }

    @Test
    @DisplayName("POST /api/posts/{postId}/likes -> 404 Not Found")
    void addLikeToPost_shouldReturnNotFound() throws Exception {
        given(postService.addLikeToPost(999L))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        mvc.perform(post("/api/posts/{postId}/likes", 999L))
                .andExpect(status().isNotFound());

        then(postService).should().addLikeToPost(999L);
    }

    @Test
    @DisplayName("PUT /api/posts/{postId}/image -> 200 OK")
    void updatePostImage_shouldReturnOk() throws Exception {
        MockMultipartFile image = new MockMultipartFile(
                "image",
                "test.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                new byte[]{0x13, 0x1F, 0x16, 0x63}
        );

        mvc.perform(multipart("/api/posts/{postId}/image", 1L)
                        .file(image)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        then(fileService).should().updatePostImage(eq(1L), any());
    }

    @Test
    @DisplayName("PUT /api/posts/{postId}/image -> 404 Not Found")
    void updatePostImage_shouldReturnNotFound() throws Exception {
        MockMultipartFile image = new MockMultipartFile(
                "image",
                "test.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "jpeg-content".getBytes()
        );

        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"))
                .when(fileService).updatePostImage(eq(999L), any());

        mvc.perform(multipart("/api/posts/{postId}/image", 999L)
                        .file(image)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isNotFound());

        then(fileService).should().updatePostImage(eq(999L), any());
    }

    @Test
    @DisplayName("GET /api/posts/{postId}/image -> 200 OK with jpeg bytes")
    void getImageByPostId_shouldReturnImage() throws Exception {
        byte[] imageBytes = new byte[]{0x13, 0x1F, 0x16, 0x63};

        given(fileService.getImageByPostId(1L)).willReturn(imageBytes);

        mvc.perform(get("/api/posts/{postId}/image", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().bytes(imageBytes));

        then(fileService).should().getImageByPostId(1L);
    }

    @Test
    @DisplayName("GET /api/posts/{postId}/image -> 404 Not Found")
    void getImageByPostId_shouldReturnNotFound() throws Exception {
        given(fileService.getImageByPostId(999L))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));

        mvc.perform(get("/api/posts/{postId}/image", 999L))
                .andExpect(status().isNotFound());

        then(fileService).should().getImageByPostId(999L);
    }

    @Test
    @DisplayName("POST /api/posts/{postId}/comments -> 201 Created")
    void createCommentByPostId_shouldReturnCreatedComment() throws Exception {
        CommentCreateDto request = CommentCreateDto.builder()
                .text("New comment to post_1")
                .build();

        CommentDto response = CommentDto.builder()
                .id(4L)
                .text("New comment to post_1")
                .build();

        given(commentService.createComment(any(CommentCreateDto.class), eq(1L))).willReturn(response);

        mvc.perform(post("/api/posts/{postId}/comments", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.text").value("New comment to post_1"));

        then(commentService).should().createComment(any(CommentCreateDto.class), eq(1L));
    }

    @Test
    @DisplayName("POST /api/posts/{postId}/comments -> 400 Bad Request when text is blank")
    void createCommentByPostId_shouldReturnBadRequest_whenTextIsBlank() throws Exception {
        CommentCreateDto request = CommentCreateDto.builder()
                .text(" ")
                .build();

        mvc.perform(post("/api/posts/{postId}/comments", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        then(commentService).should(never()).createComment(any(CommentCreateDto.class), eq(1L));
    }

    @Test
    @DisplayName("POST /api/posts/{postId}/comments -> 404 Not Found")
    void createCommentByPostId_shouldReturnNotFound() throws Exception {
        CommentCreateDto request = CommentCreateDto.builder()
                .text("Comment")
                .build();

        given(commentService.createComment(any(CommentCreateDto.class), eq(999L)))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        mvc.perform(post("/api/posts/{postId}/comments", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());

        then(commentService).should().createComment(any(CommentCreateDto.class), eq(999L));
    }

    @Test
    @DisplayName("PUT /api/posts/{postId}/comments/{commentId} -> 200 OK")
    void updateCommentById_shouldReturnUpdatedComment() throws Exception {
        CommentUpdateDto request = CommentUpdateDto.builder()
                .text("Updated comment to post_1")
                .build();

        CommentDto response = CommentDto.builder()
                .id(1L)
                .text("Updated comment to post_1")
                .build();

        given(commentService.updateCommentById(any(CommentUpdateDto.class), eq(1L), eq(1L)))
                .willReturn(response);

        mvc.perform(put("/api/posts/{postId}/comments/{commentId}", 1L, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.text").value("Updated comment to post_1"));

        then(commentService).should().updateCommentById(any(CommentUpdateDto.class), eq(1L), eq(1L));
    }

    @Test
    @DisplayName("PUT /api/posts/{postId}/comments/{commentId} -> 400 Bad Request when text is blank")
    void updateCommentById_shouldReturnBadRequest_whenTextIsBlank() throws Exception {
        CommentUpdateDto request = CommentUpdateDto.builder()
                .text(" ")
                .build();

        mvc.perform(put("/api/posts/{postId}/comments/{commentId}", 1L, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        then(commentService).should(never()).updateCommentById(any(CommentUpdateDto.class), eq(1L), eq(1L));
    }

    @Test
    @DisplayName("PUT /api/posts/{postId}/comments/{commentId} -> 404 Not Found")
    void updateCommentById_shouldReturnNotFound() throws Exception {
        CommentUpdateDto request = CommentUpdateDto.builder()
                .text("Updated missing comment")
                .build();

        given(commentService.updateCommentById(any(CommentUpdateDto.class), eq(1L), eq(999L)))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));

        mvc.perform(put("/api/posts/{postId}/comments/{commentId}", 1L, 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());

        then(commentService).should().updateCommentById(any(CommentUpdateDto.class), eq(1L), eq(999L));
    }

    @Test
    @DisplayName("GET /api/posts/{postId}/comments -> 200 OK")
    void getAllCommentsByPostId_shouldReturnCommentsList() throws Exception {
        List<CommentDto> response = List.of(
                CommentDto.builder().id(1L).text("Test comment to post_1").build(),
                CommentDto.builder().id(3L).text("Another comment to post_1").build()
        );

        given(commentService.getAllCommentsByPostId(1L)).willReturn(response);

        mvc.perform(get("/api/posts/{postId}/comments", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].text").value("Test comment to post_1"))
                .andExpect(jsonPath("$[1].id").value(3L))
                .andExpect(jsonPath("$[1].text").value("Another comment to post_1"));

        then(commentService).should().getAllCommentsByPostId(1L);
    }

    @Test
    @DisplayName("GET /api/posts/{postId}/comments -> 200 OK with empty list")
    void getAllCommentsByPostId_shouldReturnEmptyList() throws Exception {
        given(commentService.getAllCommentsByPostId(999L)).willReturn(List.of());

        mvc.perform(get("/api/posts/{postId}/comments", 999L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        then(commentService).should().getAllCommentsByPostId(999L);
    }

    @Test
    @DisplayName("GET /api/posts/{postId}/comments/{commentId} -> 200 OK")
    void getCommentById_shouldReturnComment() throws Exception {
        CommentDto response = CommentDto.builder()
                .id(2L)
                .text("Test comment to post_2")
                .build();

        given(commentService.getCommentById(2L, 2L)).willReturn(response);

        mvc.perform(get("/api/posts/{postId}/comments/{commentId}", 2L, 2L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.text").value("Test comment to post_2"));

        then(commentService).should().getCommentById(2L, 2L);
    }

    @Test
    @DisplayName("GET /api/posts/{postId}/comments/{commentId} -> 404 Not Found")
    void getCommentById_shouldReturnNotFound() throws Exception {
        given(commentService.getCommentById(1L, 999L))
                .willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));

        mvc.perform(get("/api/posts/{postId}/comments/{commentId}", 1L, 999L))
                .andExpect(status().isNotFound());

        then(commentService).should().getCommentById(1L, 999L);
    }

    @Test
    @DisplayName("DELETE /api/posts/{postId}/comments/{commentId} -> 204 No Content")
    void deleteCommentById_shouldReturnNoContent() throws Exception {
        mvc.perform(delete("/api/posts/{postId}/comments/{commentId}", 1L, 1L))
                .andExpect(status().isNoContent());

        then(commentService).should().deleteComment(1L, 1L);
    }

    @Test
    @DisplayName("DELETE /api/posts/{postId}/comments/{commentId} -> 404 Not Found")
    void deleteCommentById_shouldReturnNotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"))
                .when(commentService).deleteComment(1L, 999L);

        mvc.perform(delete("/api/posts/{postId}/comments/{commentId}", 1L, 999L))
                .andExpect(status().isNotFound());

        then(commentService).should().deleteComment(1L, 999L);
    }
}