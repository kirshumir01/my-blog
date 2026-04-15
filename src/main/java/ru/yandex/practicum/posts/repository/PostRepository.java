package ru.yandex.practicum.posts.repository;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.posts.model.Post;

@Repository
public interface PostRepository extends ListCrudRepository<Post, Long>, PostRepositoryCustom {
}
