package ru.yandex.practicum.posts.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.annotations.EscapeForLike;
import ru.yandex.practicum.comments.repository.CommentRepository;
import ru.yandex.practicum.posts.mapper.PostWithTagsRowMapper;
import ru.yandex.practicum.posts.mapper.PostWithoutTagsRowMapper;
import ru.yandex.practicum.posts.model.Post;
import ru.yandex.practicum.tags.repository.TagRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class PostRepositoryImpl implements PostRepository {

    private final NamedParameterJdbcOperations jdbcOperations;

    public PostRepositoryImpl(
            NamedParameterJdbcOperations jdbcOperations, TagRepository tagRepository, CommentRepository commentRepository) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Post createPost(Post post) {
        String sqlQuery = """
               INSERT INTO posts (title, text)
               VALUES (:title, :text)
               """;

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("title", post.getTitle())
                .addValue("text", post.getText());

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcOperations.update(sqlQuery, params, keyHolder);
        long postId = Objects.requireNonNull(keyHolder.getKey()).longValue();
        post.setId(postId);
        return post;
    }

    @Override
    public Post updatePostById(Post newPost) {
        String sqlQuery = """
               UPDATE posts
               SET title = :title, text = :text
               WHERE id = :postId
               """;

        SqlParameterSource postParams = new MapSqlParameterSource()
                .addValue("title", newPost.getTitle())
                .addValue("text", newPost.getText())
                .addValue("postId", newPost.getId());

        jdbcOperations.update(sqlQuery, postParams);
        return newPost;
    }

    @Override
    public List<Post> findPostsByTitleAndTags(
            @EscapeForLike String titleSearch, List<String> tags, int offset, int limit) {
        String sqlQuery = """
            SELECT
                p.id,
                p.title,
                p.text,
                COUNT (DISTINCT pc.comment_id) AS comments_count,
                p.likes_count,
                ARRAY_AGG(t.name) AS tags
            FROM posts AS p
            LEFT JOIN posts_comments AS pc ON p.id = pc.post_id
            LEFT JOIN posts_tags AS pt ON p.id = pt.post_id
            LEFT JOIN tags AS t ON t.id = pt.tag_id
            WHERE (
                :title_search IS NOT NULL
                AND p.title ILIKE CONCAT('%', :title_search,'%')
            )
            AND (
                :tags_count = 0
                OR p.id IN (
                    SELECT pt2.post_id
                    FROM posts_tags AS pt2
                    JOIN tags AS t2 ON pt2.tag_id = t2.id
                    WHERE LOWER(DISTINCT t2.name) = ANY (:tags_array)
                    GROUP BY pt2.post_id
                    HAVING COUNT(DISTINCT t2.id) = :tags_count
                )
            )
            GROUP BY p.id, p.title, p.text, p.likes_count
            ORDER BY p.id
            OFFSET :offset
            LIMIT :limit
        """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("title_search", titleSearch)
                .addValue("tags_array", tags)
                .addValue("tags_count", tags.size())
                .addValue("offset", offset)
                .addValue("limit", limit);

        List<Post> posts = jdbcOperations.query(sqlQuery, params, new PostWithTagsRowMapper());
        HashMap<Long, Post> postsMap = new HashMap<>();

        for (Post post : posts) {
            if (postsMap.containsKey(post.getId())) {
                postsMap.get(post.getId()).getTags().add(post.getTags().getFirst());
            } else {
                postsMap.put(post.getId(), post);
            }
        }
        return new ArrayList<>(postsMap.values());
    }

    @Override
    public List<Post> findPostsByTitleWithoutTags(
            @EscapeForLike String titleSearch, int offset, int limit) {
        String sqlQuery = """
        SELECT
                p.id,
                p.title,
                p.text,
                COUNT (DISTINCT pc.comment_id) AS comments_count,
                p.likes_count
        FROM posts AS p
        LEFT JOIN posts_comments AS pc ON p.id = pc.post_id
        WHERE (
                :title_search IS NOT NULL
                AND p.title ILIKE CONCAT('%', :title_search,'%')
            )
        GROUP BY p.id, p.title, p.text, p.likes_count
        ORDER BY p.id
        OFFSET :offset
        LIMIT :limit
        """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("title_search", titleSearch)
                .addValue("offset", offset)
                .addValue("limit", limit);

        List<Post> posts = jdbcOperations.query(sqlQuery, params, new PostWithoutTagsRowMapper());
        HashMap<Long, Post> postsMap = new HashMap<>();

        for (Post post : posts) {
            if (postsMap.containsKey(post.getId())) {
                postsMap.get(post.getId()).getTags().add(post.getTags().getFirst());
            } else {
                postsMap.put(post.getId(), post);
            }
        }
        return new ArrayList<>(postsMap.values());
    }

    @Override
    public List<Post> findPostsByTags(List<String> tags, int offset, int limit) {
        String sqlQuery = """
            SELECT
                p.id,
                p.title,
                p.text,
                COUNT (DISTINCT pc.comment_id) AS comments_count,
                p.likes_count,
                ARRAY_AGG(DISTINCT t.name) AS tags
            FROM posts AS p
            LEFT JOIN posts_comments AS pc ON p.id = pc.post_id
            LEFT JOIN posts_tags AS pt ON p.id = pt.post_id
            LEFT JOIN tags AS t ON t.id = pt.tag_id
            WHERE p.id IN (
                SELECT pt2.post_id
                FROM posts_tags AS pt2
                JOIN tags AS t2 ON pt2.tag_id = t2.id
                WHERE LOWER(t2.name) = ANY (:tags_array)
                GROUP BY pt2.post_id
                HAVING COUNT(DISTINCT t2.id) = :tags_count
            )
            GROUP BY p.id, p.title, p.text, p.likes_count
            ORDER BY p.id
            OFFSET :offset
            LIMIT :limit
        """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("tags_array", tags)
                .addValue("tags_count", tags.size())
                .addValue("offset", offset)
                .addValue("limit", limit);

        List<Post> posts = jdbcOperations.query(sqlQuery, params, new PostWithTagsRowMapper());


        return List.of();
    }

    @Override
    public long countPostsByTitleAndTags(@EscapeForLike String titleSearch, List<String> tags) {
        String sqlQuery = """
                SELECT COUNT(*) AS total_posts
                FROM posts AS p
                WHERE p.title ILIKE CONCAT('%', :title_search, '%')
                  AND p.id IN (
                    SELECT pt2.post_id
                    FROM posts_tags AS pt2
                    JOIN tags AS t2 ON pt2.tag_id = t2.id
                    WHERE LOWER(t2.name) = ANY(:tags_array)
                    GROUP BY pt2.post_id
                    HAVING COUNT(DISTINCT t2.id) = :tags_count
                  );
            """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("text", titleSearch)
                .addValue("tags", tags)
                .addValue("tags_count", tags.size());

        return jdbcOperations.queryForObject(sqlQuery, params, Long.class);
    }

    @Override
    public long countPostsByTitleWithoutTags(String titleSearch) {
        String sqlQuery = """
                SELECT COUNT(*) AS total_posts
                FROM posts AS p
                WHERE p.title ILIKE CONCAT('%', :title_search, '%');
                """;
        MapSqlParameterSource params = new MapSqlParameterSource("title_search", titleSearch);
        return jdbcOperations.queryForObject(sqlQuery, params, Long.class);
    }

    @Override
    public long countPostsByTags(List<String> tags) {
        String sqlQuery = """
                SELECT COUNT(DISTINCT pt.post_id) AS total_posts
                FROM posts_tags AS pt
                JOIN tags AS t ON pt.tag_id = t.id
                WHERE LOWER(t.name) = ANY(:tags_array)
                GROUP BY pt.post_id
                HAVING COUNT(DISTINCT t.id) = :tags_count;
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("tags_array", tags)
                .addValue("tags_count", tags.size());
        return jdbcOperations.queryForObject(sqlQuery, params, Long.class);
    }

    @Override
    public Optional<Post> findPostById(long postId) {
        String sqlQuery= """
                SELECT
                    p.id,
                    p.title,
                    p.text,
                    p.likes_count,
                    COUNT(DISTINCT pc.comment_id) AS comments_count,
                    ARRAY_AGG(t.name) AS tags
                FROM posts AS p
                LEFT OUTER JOIN posts_comments AS pc ON p.id = pc.post_id
                LEFT OUTER JOIN posts_tags AS pt ON p.id = pt.post_id
                LEFT OUTER JOIN tags AS t ON pt.tag_id = t.id
                WHERE p.id = :postId
                GROUP BY p.post_id, p.title, p.text, p.likes_count
                """;

        SqlParameterSource params = new MapSqlParameterSource("postId", postId);
        return jdbcOperations.query(sqlQuery, params, new PostWithoutTagsRowMapper()).stream().findFirst();
    }

    @Override
    public void deletePostById(long postId) {
        String sqlQuery = "DELETE FROM posts WHERE id = :postId";

        SqlParameterSource params = new MapSqlParameterSource("postId", postId);
        jdbcOperations.update(sqlQuery, params);
    }

    @Override
    public Optional<Post> addLikeToPost(long postId) {
        String sqlQuery = """
                UPDATE posts SET likes_count = likes_count + 1 WHERE post_id = :postId
                """;

        SqlParameterSource params = new MapSqlParameterSource("postId", postId);
        return jdbcOperations.query(sqlQuery, params, new PostWithoutTagsRowMapper()).stream().findFirst();
    }
}