package ru.yandex.practicum.comments.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.comments.mapper.CommentRowMapper;
import ru.yandex.practicum.comments.model.Comment;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class CommentRepositoryImpl implements CommentRepository {

    private final NamedParameterJdbcOperations jdbcOperations;

    public CommentRepositoryImpl(NamedParameterJdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Optional<Comment> createComment(Comment comment) {
        String sqlQuery = """
            INSERT INTO comments (text, post_id)
            VALUES (:text, :postId)
            """;

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("text", comment.getText())
                .addValue("postId", comment.getPost().getId());


        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcOperations.update(sqlQuery, params, keyHolder);
        comment.setId(Objects.requireNonNull(keyHolder.getKey()).longValue());

        return Optional.of(comment);
    }

    @Override
    public Optional<Comment> updateComment(Comment newComment) {
        String sqlQuery = """
            UPDATE comments
            SET text = :text
            WHERE id = :commentId
              AND post_id = :postId
            """;

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("text", newComment.getText())
                .addValue("commentId", newComment.getId())
                .addValue("postId", newComment.getPost().getId());

        int updatedRows = jdbcOperations.update(sqlQuery, params);

        if (updatedRows == 0) {
            return Optional.empty();
        }

        return findCommentById(newComment.getId(), newComment.getPost().getId());
    }

    @Override
    public List<Comment> getAllCommentsByPostId(long postId) {
        String sqlQuery = """
                SELECT *
                FROM comments
                WHERE post_id = :postId
                """;

        SqlParameterSource params = new MapSqlParameterSource("postId", postId);

        return jdbcOperations.query(sqlQuery, params, new CommentRowMapper());
    }

    @Override
    public Optional<Comment> findCommentById(long commentId, long postId) {
        String sqlQuery = """
                SELECT *
                FROM comments AS c
                WHERE c.post_id = :postId AND c.id = :commentId
                """;

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("commentId", commentId)
                .addValue("postId", postId);

        return jdbcOperations.query(sqlQuery, params, new CommentRowMapper()).stream().findFirst();
    }

    @Override
    public void deleteComment(long commentId) {
        String sqlQuery = "DELETE FROM comments WHERE id = :commentId";

        SqlParameterSource parameters = new MapSqlParameterSource("commentId", commentId);

        jdbcOperations.update(sqlQuery, parameters);
    }
}
