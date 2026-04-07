package ru.yandex.practicum.tags.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.tags.mapper.TagRowMapper;
import ru.yandex.practicum.tags.model.Tag;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class TagRepositoryImpl implements TagRepository {

    private final NamedParameterJdbcOperations jdbcOperations;

    public TagRepositoryImpl(
            NamedParameterJdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    @Transactional
    public List<Tag> saveTagsByPostId(long postId, List<Tag> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }

        List<String> normalizedTagNames = tags.stream()
                .filter(Objects::nonNull)
                .map(Tag::getName)
                .map(this::normalizeTagName)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        List<Tag> result = new ArrayList<>();

        for (String tagName : normalizedTagNames) {
            Tag tag = findTagByName(tagName).orElseGet(() -> createTag(tagName));
            addTagToPostIfAbsent(postId, tag.getId());
            result.add(tag);
        }

        return result;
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

        List<Tag> result = new ArrayList<>();

        for (String tagName : normalizedTagNames) {
            Tag tag = findTagByName(tagName).orElseGet(() -> createTag(tagName));
            addTagToPostIfAbsent(postId, tag.getId());
            result.add(tag);
        }

        return result;
    }

    private void deletePostTagLinks(long postId) {
        String sql = """
                DELETE FROM posts_tags
                WHERE post_id = :postId
                """;

        SqlParameterSource params = new MapSqlParameterSource("postId", postId);
        jdbcOperations.update(sql, params);
    }

    private Optional<Tag> findTagByName(String name) {
        String sql = """
                SELECT id, name
                FROM tags
                WHERE lower(name) = :name
                """;

        SqlParameterSource params = new MapSqlParameterSource("name", name);

        return jdbcOperations.query(sql, params, new TagRowMapper())
                .stream()
                .findFirst();
    }

    private Tag createTag(String name) {
        String sql = """
                INSERT INTO tags(name)
                VALUES (:name)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();
        SqlParameterSource params = new MapSqlParameterSource("name", name);

        jdbcOperations.update(sql, params, keyHolder, new String[]{"id"});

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

    private String normalizeTagName(String name) {
        if (name == null) {
            return null;
        }

        String normalized = name.trim().toLowerCase();
        return normalized.isEmpty() ? null : normalized;
    }
}