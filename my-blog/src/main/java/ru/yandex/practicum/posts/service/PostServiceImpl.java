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
        boolean isTagSearch = isTagQuery(searchText);

        String titleSearch = titleSearch(searchText);
        List<String> tagsSearch = tagsSearch(searchText);

        List<Post> posts = isTagSearch
                ? postRepository.findPostsByTitleAndTags(titleSearch, tagsSearch, pageNumber * pageSize, pageSize)
                : postRepository.findPostsByTitleWithoutTags(titleSearch, pageNumber * pageSize, pageSize);

        long totalElements = isTagSearch
                ? postRepository.countPostsByTitleAndTags(titleSearch, tagsSearch)
                : postRepository.countPostsByTitleWithoutTags(titleSearch);

        boolean hasPrev = pageNumber > 0;
        boolean hasNext = pageNumber < (totalElements - 1) / pageSize;
        int lastPage = (int) ((totalElements - 1) / pageSize);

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

    private boolean isTagQuery(String searchText) {
        return searchText != null && searchText.startsWith("#");
    }

    private String titleSearch(String searchText) {
        return Arrays.stream(searchText.split(" "))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .filter(s -> !s.startsWith("#"))
                .collect(Collectors.joining(" ")).trim();
    }

    private List<String> tagsSearch(String searchText) {
        return Arrays.stream(searchText.split(" "))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .filter(s -> s.startsWith("#"))
                .map(s -> s.substring(1))
                .collect(Collectors.toList());
    }
}
