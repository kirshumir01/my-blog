package ru.yandex.practicum.posts.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.comments.dto.CommentCreateDto;
import ru.yandex.practicum.comments.dto.CommentDto;
import ru.yandex.practicum.comments.dto.CommentUpdateDto;
import ru.yandex.practicum.comments.service.CommentService;
import ru.yandex.practicum.files.service.FileService;
import ru.yandex.practicum.posts.dto.PagedPostsResponse;
import ru.yandex.practicum.posts.dto.PostCreateDto;
import ru.yandex.practicum.posts.dto.PostDto;
import ru.yandex.practicum.posts.dto.PostUpdateDto;
import ru.yandex.practicum.posts.service.PostService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final FileService fileService;
    private final CommentService commentService;

    public PostController(
            PostService postService,
            FileService fileService,
            CommentService commentService
    ) {
        this.postService = postService;
        this.fileService = fileService;
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<PostDto> createPost(@RequestBody PostCreateDto postCreateDto) {
        PostDto createdPost = postService.createPost(postCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPost);
    }

    @PutMapping("/{postId}")
    public ResponseEntity<PostDto> updatePostById(
            @PathVariable Long postId,
            @RequestBody PostUpdateDto postUpdateDto) {
        postUpdateDto.setId(postId);
        PostDto updatedPost = postService.updatePostById(postUpdateDto);
        return ResponseEntity.status(HttpStatus.OK).body(updatedPost);
    }

    @GetMapping
    public ResponseEntity<PagedPostsResponse> findPostsBySearchText(
            @RequestParam @NotBlank String searchTitle,
            @RequestParam(defaultValue = "0") @Min(0) Integer pageNumber,
            @RequestParam(defaultValue = "10") @Min(1) @Max(10) Integer pageSize) {
        PagedPostsResponse posts = postService.findPostsBySearchText(
                searchTitle,
                pageNumber,
                pageSize
        );
        return ResponseEntity.status(HttpStatus.OK).body(posts);
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostDto> findPostById(@PathVariable Long postId) {
        PostDto post = postService.findPostById(postId);
        return ResponseEntity.status(HttpStatus.OK).body(post);
    }

    @DeleteMapping(value = "/{postId}")
    public ResponseEntity<Void> deletePostById(@PathVariable Long postId) {
        postService.deletePostById(postId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/{postId}/likes")
    public ResponseEntity<PostDto> addLikeToPost(@PathVariable Long postId) {
        PostDto post = postService.addLikeToPost(postId);
        return ResponseEntity.status(HttpStatus.OK).body(post);
    }

    @PutMapping("/{postId}/image")
    public ResponseEntity<Void> updatePostImage(
            @PathVariable @Positive Long postId,
            @RequestParam("image") MultipartFile imageFile) {
        fileService.updatePostImage(postId, imageFile);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping(
            value = "/{postId}/image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<byte[]> getImageByPostId(@PathVariable @Positive Long postId) throws IOException {
        byte[] file = fileService.getImageByPostId(postId);

        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.IMAGE_JPEG)
                .body(file);
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<CommentDto> createCommentByPostId(
            @PathVariable @Positive Long postId,
            @RequestBody CommentCreateDto commentCreateDto) {
        commentCreateDto.setPostId(postId);

        CommentDto comment = commentService.createComment(commentCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }

    @PutMapping("/{postId}/comments/{commentId}")
    public ResponseEntity<CommentDto> updateCommentById(
            @PathVariable @Positive Long postId,
            @PathVariable @Positive Long commentId,
            @RequestBody CommentUpdateDto commentUpdateDto) {
        commentUpdateDto.setId(commentId);
        commentUpdateDto.setPostId(postId);

        CommentDto updatedComment = commentService.updateCommentById(commentUpdateDto);
        return ResponseEntity.status(HttpStatus.OK).body(updatedComment);
    }

    @GetMapping("/{postId}/comments")
    public ResponseEntity<List<CommentDto>> getAllCommentsByPostId(@PathVariable @Positive Long postId) {
        List<CommentDto> comments = commentService.getAllCommentsByPostId(postId);
        return ResponseEntity.status(HttpStatus.OK).body(comments);
    }

    @GetMapping("/{postId}/comments/{commentId}")
    public ResponseEntity<CommentDto> getCommentById(
            @PathVariable @Positive Long postId,
            @PathVariable @Positive Long commentId) {
        CommentDto comment = commentService.getCommentById(postId, commentId);
        return ResponseEntity.status(HttpStatus.OK).body(comment);
    }

    @DeleteMapping("/{postId}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable @Positive Long postId,
            @PathVariable @Positive Long commentId) {
        commentService.deleteComment(postId, commentId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}