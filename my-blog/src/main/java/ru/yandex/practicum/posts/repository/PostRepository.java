package ru.yandex.practicum.posts.repository;

import ru.yandex.practicum.posts.model.Post;

import java.util.List;
import java.util.Optional;

public interface PostRepository {

    Post createPost(Post post);

    Post updatePostById(Post newPost);

    List<Post> findPostsByTitleAndTags(String text, List<String> tags, int offset, int limit);

    List<Post> findPostsByTitleWithoutTags(String text, int offset, int limit);

    long countPostsByTitleAndTags(String text, List<String> tags);

    long countPostsByTitleWithoutTags(String text);

    Optional<Post> findPostById(long postId);

    void deletePostById(long postId);

    Optional<Post> addLikeToPost(long postId);
}
