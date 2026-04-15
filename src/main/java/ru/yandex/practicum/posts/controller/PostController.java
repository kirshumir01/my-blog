package ru.yandex.practicum.posts.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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
    public ResponseEntity<PostDto> createPost(@Valid @RequestBody PostCreateDto postCreateDto) {
        PostDto createdPost = postService.createPost(postCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPost);
    }

    @PutMapping("/{postId}")
    public ResponseEntity<PostDto> updatePostById(
            @PathVariable Long postId,
            @Valid @RequestBody PostUpdateDto postUpdateDto) {
        postUpdateDto.setId(postId);
        PostDto updatedPost = postService.updatePostById(postUpdateDto);
        return ResponseEntity.status(HttpStatus.OK).body(updatedPost);
    }

    @GetMapping
    public ResponseEntity<PagedPostsResponse> findPostsBySearchText(
            @RequestParam String search,
            @RequestParam(defaultValue = "0") Integer pageNumber,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PagedPostsResponse posts = postService.findPostsBySearchText(
                search,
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
            @PathVariable Long postId,
            @RequestParam("image") MultipartFile imageFile) {
        fileService.updatePostImage(postId, imageFile);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/{postId}/image")
    public ResponseEntity<byte[]> getImageByPostId(@PathVariable Long postId) {
        byte[] file = fileService.getImageByPostId(postId);

        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.IMAGE_JPEG)
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(file);
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<CommentDto> createCommentByPostId(
            @PathVariable Long postId,
            @Valid @RequestBody CommentCreateDto commentCreateDto) {
        CommentDto comment = commentService.createComment(commentCreateDto, postId);
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }

    @PutMapping("/{postId}/comments/{commentId}")
    public ResponseEntity<CommentDto> updateCommentById(
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @Valid @RequestBody CommentUpdateDto commentUpdateDto) {
        CommentDto updatedComment = commentService.updateCommentById(commentUpdateDto, postId, commentId);
        return ResponseEntity.status(HttpStatus.OK).body(updatedComment);
    }

    @GetMapping("/{postId}/comments")
    public ResponseEntity<List<CommentDto>> getAllCommentsByPostId(@PathVariable Long postId) {
        List<CommentDto> comments = commentService.getAllCommentsByPostId(postId);
        return ResponseEntity.status(HttpStatus.OK).body(comments);
    }

    @GetMapping("/{postId}/comments/{commentId}")
    public ResponseEntity<CommentDto> getCommentById(
            @PathVariable Long postId,
            @PathVariable Long commentId) {
        CommentDto comment = commentService.getCommentById(postId, commentId);
        return ResponseEntity.status(HttpStatus.OK).body(comment);
    }

    @DeleteMapping("/{postId}/comments/{commentId}")
    public ResponseEntity<Void> deleteCommentById(
            @PathVariable Long postId,
            @PathVariable Long commentId) {
        commentService.deleteComment(postId, commentId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}