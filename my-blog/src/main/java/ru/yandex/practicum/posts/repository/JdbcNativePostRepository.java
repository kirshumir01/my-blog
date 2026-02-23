package ru.yandex.practicum.posts.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.posts.mapper.PostRowMapper;
import ru.yandex.practicum.posts.model.Post;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcNativePostRepository implements PostRepository {

    private final NamedParameterJdbcOperations jdbcOperations;

    public JdbcNativePostRepository(
            NamedParameterJdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Post create(Post post) {
        String sqlInsertPost = """
               INSERT INTO posts (title, text)
               VALUES (:title, :text)
               RETURNING id
               """;

        SqlParameterSource postParams = new MapSqlParameterSource()
                .addValue("title", post.getTitle())
                .addValue("text", post.getText());

        Long postId = jdbcOperations.queryForObject(sqlInsertPost, postParams, Long.class);

        if (post.getTags() != null && !post.getTags().isEmpty()) {
            String sqlInsertTags = "INSERT INTO posts_tags (post_id, tag) VALUES (:postId, :tag)";

            List<MapSqlParameterSource> tagParameters = post.getTags().stream()
                    .map(tag -> new MapSqlParameterSource()
                            .addValue("postId", postId)
                            .addValue("tag", tag))
                    .toList();

            jdbcOperations.batchUpdate(sqlInsertTags, tagParameters.toArray(new SqlParameterSource[0]));
        }

        post.setId(postId);
        return post;
    }

    @Override
    public List<Post> getAllByText(String searchText) {
        String sqlQuery= """
                SELECT
                    p.id,
                    p.title,
                    CASE
                        WHEN LENGTH(p.text) > 128
                        THEN CONCAT(SUBSTRING(p.text, 1, 125), '...')
                        ELSE p.text
                    END AS text,
                    p.likes_count,
                    p.comments_count,
                    COALESCE(ARRAY_AGG(pt.tag) FILTER (WHERE pt.tag IS NOT NULL), '{}') AS tags
                FROM posts AS p
                LEFT JOIN posts_tags AS pt ON pt.post_id = p.id
                WHERE p.text ILIKE CONCAT('%', :searchText, '%')
                GROUP BY p.id, p.title, p.text, p.likes_count, p.comments_count
                """;

        return jdbcOperations.query(sqlQuery, new PostRowMapper());
    }

    @Override
    public Optional<Post> getById(long postId) {
        String sqlQuery= """
                SELECT
                    p.id,
                    p.title,
                    p.text,
                    p.likes_count,
                    p.comments_count,
                    COALESCE(ARRAY_AGG(pt.tag) FILTER (WHERE pt.tag IS NOT NULL), '{}') AS tags
                FROM posts AS p
                LEFT JOIN posts_tags AS pt ON pt.post_id = p.id
                WHERE p.id = :postId
                GROUP BY p.id, p.title, p.text, p.likes_count, p.comments_count
                """;

        SqlParameterSource parameters = new MapSqlParameterSource("id", postId);
        return jdbcOperations.query(sqlQuery, parameters, new PostRowMapper()).stream().findFirst();
    }

    @Override
    public Post update(Post newPost) {
        String sqlUpdatePost = """
               UPDATE posts
               SET title = :title, text = :text
               WHERE id = :id
               """;

        SqlParameterSource postParams = new MapSqlParameterSource()
                .addValue("title", newPost.getTitle())
                .addValue("text", newPost.getText())
                .addValue("id", newPost.getId());

        jdbcOperations.update(sqlUpdatePost, postParams);

        String sqlDeleteTags = "DELETE FROM posts_tags WHERE post_id = :postId";
        SqlParameterSource deleteParams = new MapSqlParameterSource("postId", newPost.getId());
        jdbcOperations.update(sqlDeleteTags, deleteParams);

        if (newPost.getTags() != null && !newPost.getTags().isEmpty()) {
            String sqlInsertTags = "INSERT INTO posts_tags (post_id, tag) VALUES (:postId, :tag)";

            List<MapSqlParameterSource> tagParameters = newPost.getTags().stream()
                    .map(tag -> new MapSqlParameterSource()
                            .addValue("postId", newPost.getId())
                            .addValue("tag", tag))
                    .toList();

            jdbcOperations.batchUpdate(sqlInsertTags, tagParameters.toArray(new SqlParameterSource[0]));
        }

        return newPost;
    }

    @Override
    public void delete(long postId) {
        String sqlDeleteTags = "DELETE FROM posts_tags WHERE post_id = :postId";
        SqlParameterSource tagsParams = new MapSqlParameterSource("postId", postId);
        jdbcOperations.update(sqlDeleteTags, tagsParams);

        String sqlDeletePost = "DELETE FROM posts WHERE id = :postId";
        SqlParameterSource postParams = new MapSqlParameterSource("postId", postId);
        jdbcOperations.update(sqlDeletePost, postParams);
    }
}