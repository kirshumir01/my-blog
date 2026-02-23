package ru.yandex.practicum.posts.service;

import ru.yandex.practicum.posts.dto.PostCreateDto;
import ru.yandex.practicum.posts.dto.PostDto;
import ru.yandex.practicum.posts.dto.PostUpdateDto;

import java.util.List;

public interface PostService {

    public PostDto createPost(PostCreateDto postCreateDto);

    public List<PostDto> getPostsByText(String search, Integer pageNumber, Integer pageSize);

    public PostDto getPostById(Long postId);

    public PostDto updatePostById(Long postId, PostUpdateDto postUpdateDto);

    public void deletePostById(Long postId);

    public PostDto addLike(Long postId);
}
