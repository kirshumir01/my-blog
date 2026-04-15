package ru.yandex.practicum.posts.repository;

import ru.yandex.practicum.posts.model.Post;

import java.util.List;
import java.util.Optional;

public interface PostRepositoryCustom {

    Optional<Post> createPost(Post post);

    Optional<Post> updatePostById(Post newPost);

    List<Post> findPostsByTitleAndTags(String titleSearch, List<String> tags, int offset, int limit);

    List<Post> findPostsByTitleWithoutTags(String titleSearch, int offset, int limit);

    List<Post> findPostsByTags(List<String> tags, int offset, int limit);

    long countPostsByTitleAndTags(String titleSearch, List<String> tags);

    long countPostsByTitleWithoutTags(String titleSearch);

    long countPostsByTags(List<String> tags);

    Optional<Post> findPostById(long postId);

    int deletePostById(long postId);

    Optional<Post> addLikeToPost(long postId);
}
