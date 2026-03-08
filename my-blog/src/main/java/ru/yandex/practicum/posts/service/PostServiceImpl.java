package ru.yandex.practicum.posts.service;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.comments.repository.CommentRepository;
import ru.yandex.practicum.exception.NotFoundException;
import ru.yandex.practicum.posts.dto.PagedPostsResponse;
import ru.yandex.practicum.posts.dto.PostCreateDto;
import ru.yandex.practicum.posts.dto.PostDto;
import ru.yandex.practicum.posts.dto.PostUpdateDto;
import ru.yandex.practicum.posts.mapper.PostMapper;
import ru.yandex.practicum.posts.model.Post;
import ru.yandex.practicum.posts.repository.PostRepository;
import ru.yandex.practicum.tags.mapper.TagMapper;
import ru.yandex.practicum.tags.model.Tag;
import ru.yandex.practicum.tags.repository.TagRepository;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final TagRepository tagRepository;
    private final CommentRepository commentRepository;

    public PostServiceImpl(PostRepository postRepository, TagRepository tagRepository, CommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.tagRepository = tagRepository;
        this.commentRepository = commentRepository;
    }

    @Override
    @Transactional
    public PostDto createPost(PostCreateDto postCreateDto) {
        Post post = PostMapper.toPost(postCreateDto);
        Post createdPost = postRepository.createPost(post);
        List<Tag> tags = tagRepository.saveTagsByPostId(createdPost.getId(), post.getTags());
        createdPost.setTags(tags);
        return PostMapper.toPostDto(createdPost);
    }

    @Override
    @Transactional
    public PostDto updatePostById(PostUpdateDto postUpdateDto) {
        Post post = postRepository.findPostById(postUpdateDto.getId()).orElseThrow(
                () -> new NotFoundException(String.format("Post not found by id = %d", postUpdateDto.getId())));

        post.setTitle(Objects.requireNonNullElse(postUpdateDto.getTitle(), post.getTitle()));
        post.setText(Objects.requireNonNullElse(postUpdateDto.getText(), post.getText()));
        if (!postUpdateDto.getTags().isEmpty()) {
            List<Tag> updatedTags = tagRepository.updateTagsByPostId(
                    postUpdateDto.getId(), TagMapper.toTagList(postUpdateDto.getTags()));
            post.setTags(updatedTags);
        }
        return PostMapper.toPostDto(postRepository.updatePostById(post));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedPostsResponse findPostsBySearchText(
            String searchText,
            @Min(1) Integer pageNumber,
            @Min(1) @Max(10) Integer pageSize) {

        String titleSearch = titleSearch(searchText);
        List<String> tagsSearch = tagsSearch(searchText);

        boolean hasTags = !tagsSearch.isEmpty();
        boolean hasTitleKeywords = !titleSearch.isEmpty();

        List<Post> posts;
        long totalElements;

        if (hasTags && hasTitleKeywords) {
            posts = postRepository.findPostsByTitleAndTags(
                    titleSearch, tagsSearch, pageNumber * pageSize, pageSize);
            totalElements = postRepository.countPostsByTitleAndTags(titleSearch, tagsSearch);
        } else if (hasTags) {
            posts = postRepository.findPostsByTags(tagsSearch, pageNumber * pageSize, pageSize);
            totalElements = postRepository.countPostsByTags(tagsSearch);
        } else {
            posts = postRepository.findPostsByTitleWithoutTags(titleSearch, pageNumber * pageSize, pageSize);
            totalElements = postRepository.countPostsByTitleWithoutTags(titleSearch);
        }

        boolean hasPrev = pageNumber > 0;
        boolean hasNext = pageNumber < (totalElements + pageSize - 1) / pageSize;
        int lastPage = (int) ((totalElements + pageSize- 1) / pageSize);

        return PostMapper.toPagedPostsResponse(posts, hasPrev, hasNext, lastPage);
    }

    @Override
    @Transactional(readOnly = true)
    public PostDto findPostById(Long postId) {
        Post post = postRepository.findPostById(postId).orElseThrow(
                () -> new NotFoundException(String.format("Post not found by id = %d", postId)));
        return PostMapper.toPostDto(post);
    }

    @Override
    public void deletePostById(Long postId) {
        postRepository.deletePostById(postId);
    }

    @Override
    @Transactional
    public PostDto addLikeToPost(Long postId) {
        Post post = postRepository.findPostById(postId).orElseThrow(
                () -> new NotFoundException(String.format("Post not found by id = %d", postId)));

        int likes = post.getLikesCount() + 1;
        post.setLikesCount(likes);

        return PostMapper.toPostDto(post);
    }

    private String titleSearch(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) return "";

        return Arrays.stream(searchText.split(" "))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .filter(s -> !s.startsWith("#"))
                .collect(Collectors.joining(" ")).trim();
    }

    private List<String> tagsSearch(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) return Collections.emptyList();

        return Arrays.stream(searchText.split(" "))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .filter(s -> s.startsWith("#"))
                .map(s -> s.substring(1))
                .collect(Collectors.toList());
    }
}
