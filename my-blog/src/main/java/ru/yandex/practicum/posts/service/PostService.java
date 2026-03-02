package ru.yandex.practicum.posts.service;

import ru.yandex.practicum.posts.dto.PagedPostsResponse;
import ru.yandex.practicum.posts.dto.PostCreateDto;
import ru.yandex.practicum.posts.dto.PostDto;
import ru.yandex.practicum.posts.dto.PostUpdateDto;
import ru.yandex.practicum.posts.model.Post;

import java.util.List;

public interface PostService {

    PostDto createPost(PostCreateDto postCreateDto);

    PostDto updatePostById(PostUpdateDto postUpdateDto);

    PagedPostsResponse findPostsBySearchText(String searchText, Integer pageNumber, Integer pageSize);

    PostDto findPostById(Long postId);

    void deletePostById(Long postId);

    PostDto addLikeToPost(Long postId);
}
