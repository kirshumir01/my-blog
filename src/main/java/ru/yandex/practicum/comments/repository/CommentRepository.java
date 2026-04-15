package ru.yandex.practicum.comments.repository;

import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.comments.model.Comment;
import ru.yandex.practicum.posts.model.Post;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommentRepository extends ListCrudRepository<Comment, Long> {

    List<Comment> findAllByPost(AggregateReference<Post, Long> post);

    Optional<Comment> findByIdAndPost(Long id, AggregateReference<Post, Long> post);

    default List<Comment> getAllCommentsByPostId(long postId) {
        return findAllByPost(AggregateReference.to(postId));
    }

    default Optional<Comment> findCommentById(long commentId, long postId) {
        return findByIdAndPost(commentId, AggregateReference.to(postId));
    }
}
