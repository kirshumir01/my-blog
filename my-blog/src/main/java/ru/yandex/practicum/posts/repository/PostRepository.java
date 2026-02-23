package ru.yandex.practicum.posts.repository;

import ru.yandex.practicum.posts.model.Post;

import java.util.List;
import java.util.Optional;

public interface PostRepository {

    Post create(Post post);

    List<Post> getAllByText(String text);

    Optional<Post> getById(long postId);

    Post update(Post newPost);

    void delete(long postId);
}
