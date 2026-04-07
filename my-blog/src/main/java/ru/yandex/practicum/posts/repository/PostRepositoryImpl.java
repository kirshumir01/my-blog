package ru.yandex.practicum.posts.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.annotations.EscapeForLike;
import ru.yandex.practicum.posts.mapper.PostRowMapper;
import ru.yandex.practicum.posts.model.Post;
import ru.yandex.practicum.tags.model.Tag;

import java.util.*;

@Repository
public class PostRepositoryImpl implements PostRepository {

    private final NamedParameterJdbcOperations jdbcOperations;

    public PostRepositoryImpl(
            NamedParameterJdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Optional<Post> createPost(Post post) {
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
        return Optional.of(post);
    }

    @Override
    public Optional<Post> updatePostById(Post newPost) {
        String sqlQuery = """
           UPDATE posts
           SET title = :title, text = :text
           WHERE id = :postId
           """;

        SqlParameterSource postParams = new MapSqlParameterSource()
                .addValue("title", newPost.getTitle())
                .addValue("text", newPost.getText())
                .addValue("postId", newPost.getId());

        int updatedRows = jdbcOperations.update(sqlQuery, postParams);

        if (updatedRows == 0) {
            return Optional.empty();
        }

        return findPostById(newPost.getId());
    }

    @Override
    public List<Post> findPostsByTitleWithoutTags(
            @EscapeForLike String titleSearch, int offset, int limit) {
        return findPosts(normalizeWords(titleSearch), List.of(), true, offset, limit);
    }

    @Override
    public List<Post> findPostsByTags(List<String> tags, int offset, int limit) {
        return findPosts(List.of(), normalizeTags(tags), false, offset, limit);
    }

    @Override
    public List<Post> findPostsByTitleAndTags(
            @EscapeForLike String titleSearch, List<String> tags, int offset, int limit) {
        return findPosts(normalizeWords(titleSearch), normalizeTags(tags), false, offset, limit);
    }

    @Override
    public long countPostsByTitleAndTags(@EscapeForLike String titleSearch, List<String> tags) {
        List<String> searchingWords = normalizeWords(titleSearch);
        List<String> normalizedTags = normalizeTags(tags);

        StringBuilder sqlQuery = new StringBuilder("""
        SELECT COUNT(*)
        FROM posts p
        WHERE 1 = 1
        """);

        MapSqlParameterSource params = new MapSqlParameterSource();

        if (!normalizedTags.isEmpty()) {
            sqlQuery.append("""
            AND EXISTS (
                SELECT 1
                FROM posts_tags pt
                JOIN tags t ON t.id = pt.tag_id
                WHERE pt.post_id = p.id
                  AND LOWER(t.name) IN (:tags)
            )
            """);
            params.addValue("tags", normalizedTags);
        }

        if (!searchingWords.isEmpty()) {
            sqlQuery.append("AND (\n");
            for (int i = 0; i < searchingWords.size(); i++) {
                if (i > 0) {
                    sqlQuery.append(" OR ");
                }
                sqlQuery.append("LOWER(p.title) LIKE :word").append(i);
                params.addValue("word" + i, "%" + searchingWords.get(i) + "%");
            }
            sqlQuery.append("\n)\n");
        }

        Long count = jdbcOperations.queryForObject(sqlQuery.toString(), params, Long.class);

        return count == null ? 0 : count;
    }

    @Override
    public long countPostsByTitleWithoutTags(String titleSearch) {
        List<String> searchingWords = Arrays.stream(titleSearch.split("\\s+"))
                .map(String::trim)
                .filter(word -> !word.isEmpty())
                .map(String::toLowerCase)
                .toList();

        StringBuilder sqlQuery = new StringBuilder("""
            SELECT COUNT(*)
            FROM posts p
            WHERE 1 = 1
            """);

        MapSqlParameterSource params = new MapSqlParameterSource();

        for (int i = 0; i < searchingWords.size(); i++) {
            sqlQuery.append(" AND LOWER(p.title) LIKE :word").append(i);
            params.addValue("word" + i, "%" + searchingWords.get(i) + "%");
        }

        Long count = jdbcOperations.queryForObject(sqlQuery.toString(), params, Long.class);

        return count == null ? 0 : count;
    }

    @Override
    public long countPostsByTags(List<String> tags) {
        String sqlQuery = """
                SELECT COUNT(*)
                FROM posts AS p
                WHERE EXISTS (
                    SELECT 1
                    FROM posts_tags AS pt
                    JOIN tags AS t ON t.id = pt.tag_id
                    WHERE pt.post_id = p.id
                        AND LOWER(t.name) IN (:tags)
                )
                """;

        List<String> normalizedTags = tags.stream()
                                .map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .map(String::toLowerCase)
                                .toList();

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("tags", normalizedTags);

        Long count = jdbcOperations.queryForObject(sqlQuery, params, Long.class);

        return count == null ? 0 : count;
    }

    @Override
    public Optional<Post> findPostById(long postId) {
        String sqlQuery = """
            SELECT
                p.id,
                p.title,
                p.text,
                p.likes_count,
                (
                    SELECT COUNT(*)
                    FROM comments AS c
                    WHERE c.post_id = p.id
                ) AS comments_count
            FROM posts AS p
            WHERE p.id = :postId
            """;

        SqlParameterSource params = new MapSqlParameterSource("postId", postId);

        List<Post> posts = jdbcOperations.query(sqlQuery, params, new PostRowMapper());

        loadTagsForPosts(posts);

        return posts.stream().findFirst();
    }

    @Override
    public int deletePostById(long postId) {
        String sqlQuery = "DELETE FROM posts WHERE id = :postId";

        SqlParameterSource params = new MapSqlParameterSource("postId", postId);

        return jdbcOperations.update(sqlQuery, params);
    }

    @Override
    public Optional<Post> addLikeToPost(long postId) {
        String updateQuery = """
        UPDATE posts
        SET likes_count = (likes_count + 1)
        WHERE id = :postId
        """;

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("postId", postId);
        int updatedRows = jdbcOperations.update(updateQuery, params);

        if (updatedRows == 0) {
            return Optional.empty();
        }

        return findPostById(postId);
    }

    private List<Post> findPosts(
            List<String> words,
            List<String> tags,
            boolean matchAllWords,
            int offset,
            int limit) {

        StringBuilder sqlQuery = new StringBuilder(baseSelectQuery());
        MapSqlParameterSource params = baseParams(offset, limit);

        appendTagsExistsCondition(sqlQuery, params, tags);

        if (matchAllWords) {
            appendTitleConditionAllWords(sqlQuery, params, words);
        } else {
            appendTitleConditionAnyWord(sqlQuery, params, words);
        }

        appendOrderAndPaging(sqlQuery);

        List<Post> posts = jdbcOperations.query(sqlQuery.toString(), params, new PostRowMapper());

        loadTagsForPosts(posts);

        return posts;
    }

    private List<String> normalizeWords(String titleSearch) {
        if (titleSearch == null || titleSearch.isBlank()) {
            return List.of();
        }

        return Arrays.stream(titleSearch.split("\\s+"))
                .map(String::trim)
                .filter(word -> !word.isEmpty())
                .map(String::toLowerCase)
                .toList();
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }

        return tags.stream()
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .map(String::toLowerCase)
                .toList();
    }

    private String baseSelectQuery() {
        return """
        SELECT
            p.id,
            p.title,
            p.text,
            p.likes_count,
            (
                SELECT COUNT(*)
                FROM comments AS c
                WHERE c.post_id = p.id
            ) AS comments_count
        FROM posts p
        WHERE 1 = 1
        """;
    }

    private MapSqlParameterSource baseParams(int offset, int limit) {
        return new MapSqlParameterSource()
                .addValue("offset", offset)
                .addValue("limit", limit);
    }

    private void appendTagsExistsCondition(
            StringBuilder sqlQuery,
            MapSqlParameterSource params,
            List<String> tags) {

        if (tags == null || tags.isEmpty()) {
            return;
        }

        sqlQuery.append("""
        AND EXISTS (
            SELECT 1
            FROM posts_tags pt
            JOIN tags t ON t.id = pt.tag_id
            WHERE pt.post_id = p.id
              AND LOWER(t.name) IN (:tags)
        )
        """);

        params.addValue("tags", tags);
    }

    private void appendTitleConditionAllWords(
            StringBuilder sqlQuery,
            MapSqlParameterSource params,
            List<String> words) {

        if (words == null || words.isEmpty()) {
            return;
        }

        for (int i = 0; i < words.size(); i++) {
            sqlQuery.append("AND LOWER(p.title) LIKE :word").append(i).append("\n");
            params.addValue("word" + i, "%" + words.get(i) + "%");
        }
    }

    private void appendTitleConditionAnyWord(
            StringBuilder sqlQuery,
            MapSqlParameterSource params,
            List<String> words) {

        if (words == null || words.isEmpty()) {
            return;
        }

        sqlQuery.append("AND (\n");

        for (int i = 0; i < words.size(); i++) {
            if (i > 0) {
                sqlQuery.append(" OR ");
            }
            sqlQuery.append("LOWER(p.title) LIKE :word").append(i);
            params.addValue("word" + i, "%" + words.get(i) + "%");
        }

        sqlQuery.append("\n)\n");
    }

    private void appendOrderAndPaging(StringBuilder sqlQuery) {
        sqlQuery.append("""
        ORDER BY p.id
        LIMIT :limit
        OFFSET :offset
        """);
    }

    private void loadTagsForPosts(List<Post> posts) {
        if (posts==null || posts.isEmpty()) {
            return;
        }

        List<Long> postIds = posts.stream()
                .map(Post::getId)
                .toList();

        String sqlQuery = """
                SELECT
                    pt.post_id,
                    t.id AS tag_id,
                    t.name AS tag_name
                FROM posts_tags AS pt
                JOIN tags AS t ON t.id = pt.tag_id
                WHERE pt.post_id IN (:postIds)
                ORDER BY pt.post_id, t.id
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("postIds", postIds);

        Map<Long, List<Tag>> tagsByPostId = new HashMap<>();

        jdbcOperations.query(sqlQuery, params, rs -> {
            long postId = rs.getLong("post_id");

            Tag tag = new Tag();
            tag.setId(rs.getLong("tag_id"));
            tag.setName(rs.getString("tag_name"));

            tagsByPostId.computeIfAbsent(postId, k -> new ArrayList<>()).add(tag);
        });

        for (Post post : posts) {
            post.setTags(tagsByPostId.getOrDefault(post.getId(), Collections.emptyList()));
        }
    }
}