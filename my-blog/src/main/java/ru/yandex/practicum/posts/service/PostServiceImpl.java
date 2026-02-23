package ru.yandex.practicum.posts.service;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.exception.NotFoundException;
import ru.yandex.practicum.posts.dto.PostCreateDto;
import ru.yandex.practicum.posts.dto.PostDto;
import ru.yandex.practicum.posts.dto.PostUpdateDto;
import ru.yandex.practicum.posts.mapper.PostMapper;
import ru.yandex.practicum.posts.model.Post;
import ru.yandex.practicum.posts.repository.PostRepository;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;

    public PostServiceImpl(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Override
    public PostDto createPost(PostCreateDto postCreateDto) {
        Post post = PostMapper.toPost(postCreateDto);
        return PostMapper.toPostDto(postRepository.create(post));
    }

    @Override
    public List<PostDto> getPostsByText(String search, Integer pageNumber, Integer pageSize) {
        return postRepository.getAllByText(search)
                .stream()
                .map(PostMapper::toPostDto)
                .collect(Collectors.toList());
    }

    @Override
    public PostDto getPostById(Long postId) {
        Post post = postRepository.getById(postId).orElseThrow(
                () -> new NotFoundException(String.format("Post not found by id = %d", postId)));
        return PostMapper.toPostDto(post);
    }

    @Override
    public PostDto updatePostById(Long postId, PostUpdateDto postUpdateDto) {
        Post post = postRepository.getById(postId).orElseThrow(
                () -> new NotFoundException(String.format("Post not found by id = %d", postUpdateDto.getId())));

        post.setTitle(Objects.requireNonNullElse(postUpdateDto.getTitle(), post.getTitle()));
        post.setText(Objects.requireNonNullElse(postUpdateDto.getText(), post.getText()));
        post.setTags(Objects.requireNonNullElse(postUpdateDto.getTags(), post.getTags()));

        return PostMapper.toPostDto(postRepository.update(post));
    }

    @Override
    public void deletePostById(Long postId) {
        postRepository.delete(postId);

    }

    @Override
    public PostDto addLike(Long postId) {
        Post post = postRepository.getById(postId).orElseThrow(
                () -> new NotFoundException(String.format("Post not found by id = %d", postId)));

        int likes = post.getLikesCount() + 1;
        post.setLikesCount(likes);

        return PostMapper.toPostDto(post);
    }
}
