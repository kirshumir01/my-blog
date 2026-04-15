package ru.yandex.practicum.tags.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.tags.model.Tag;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@RequiredArgsConstructor
public class TagRepositoryImpl implements TagRepositoryCustom {

    private final NamedParameterJdbcOperations jdbcOperations;

    @Override
    @Transactional
    public List<Tag> saveTagsByPostId(long postId, List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }

        List<String> normalizedTagNames = tags.stream()
                .map(this::normalizeTagName)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        return saveNormalizedTagsForPost(postId, normalizedTagNames);
    }

    @Override
    @Transactional
    public List<Tag> updateTagsByPostId(long postId, List<String> tagNames) {
        deletePostTagLinks(postId);

        if (tagNames == null || tagNames.isEmpty()) {
            return List.of();
        }

        List<String> normalizedTagNames = tagNames.stream()
                .map(this::normalizeTagName)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        return saveNormalizedTagsForPost(postId, normalizedTagNames);
    }

    private void deletePostTagLinks(long postId) {
        String sql = """
                DELETE FROM posts_tags
                WHERE post_id = :postId
                """;

        SqlParameterSource params = new MapSqlParameterSource("postId", postId);
        jdbcOperations.update(sql, params);
    }

    private String normalizeTagName(String name) {
        if (name == null) {
            return null;
        }

        String normalized = name.trim().toLowerCase();
        return normalized.isEmpty() ? null : normalized;
    }

    private List<Tag> saveNormalizedTagsForPost(long postId, List<String> normalizedTagNames) {
        List<Tag> result = new ArrayList<>();

        for (String tagName : normalizedTagNames) {
            Tag tag = findByNameIgnoreCase(tagName).orElseGet(() -> saveTag(tagName));

            addTagToPostIfAbsent(postId, tag.getId());
            result.add(tag);
        }

        return result;
    }

    private Optional<Tag> findByNameIgnoreCase(String name) {
        String sqlQuery = """
            SELECT id, name
            FROM tags
            WHERE LOWER(name) = LOWER(:name)
            """;

        List<Tag> tags = jdbcOperations.query(
                sqlQuery,
                new MapSqlParameterSource("name", name),
                (rs, rowNum) -> Tag.builder()
                        .id(rs.getLong("id"))
                        .name(rs.getString("name"))
                        .build()
        );

        return tags.stream().findFirst();
    }

    private Tag saveTag(String name) {
        String sqlQuery = """
            INSERT INTO tags(name)
            VALUES (:name)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();
        SqlParameterSource params = new MapSqlParameterSource("name", name);

        jdbcOperations.update(
                sqlQuery,
                params,
                keyHolder,
                new String[]{"id"}
        );

        Number key = keyHolder.getKey();

        if (key == null) {
            throw new IllegalStateException("Failed to create tag: " + name);
        }

        return Tag.builder()
                .id(key.longValue())
                .name(name)
                .build();
    }

    private void addTagToPostIfAbsent(long postId, long tagId) {
        String existsSql = """
                SELECT COUNT(*)
                FROM posts_tags
                WHERE post_id = :postId AND tag_id = :tagId
                """;

        SqlParameterSource existsParams = new MapSqlParameterSource()
                .addValue("postId", postId)
                .addValue("tagId", tagId);

        Integer count = jdbcOperations.queryForObject(existsSql, existsParams, Integer.class);
        if (count != null && count > 0) {
            return;
        }

        String insertSql = """
                INSERT INTO posts_tags(post_id, tag_id)
                VALUES (:postId, :tagId)
                """;

        jdbcOperations.update(insertSql, existsParams);
    }
}