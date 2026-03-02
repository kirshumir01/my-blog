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

import java.util.List;
import java.util.Objects;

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
        tags.forEach(tag -> saveSingleTag(postId, tag));
        return tags;
    }

    @Override
    @Transactional
    public List<Tag> updateTagsByPostId(long postId, List<Tag> tags) {
        tags.forEach(tag -> updateSingleTag(postId, tag));
        return tags;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tag> getTagsByPostId(long postId) {
        String sqlQuery = """
                SELECT *
                FROM tags AS t
                JOIN posts_tags AS pt ON pt.post_id = t.post_id
                WHERE post_id = :postId
                """;

        SqlParameterSource params = new MapSqlParameterSource("postId", postId);

        return jdbcOperations.query(sqlQuery, params, new TagRowMapper());
    }

    @Override
    @Transactional
    public void deleteTagsByPostId(long postId) {
        String sqlQuery = "DELETE FROM posts_tags WHERE post_id = :postId";
        SqlParameterSource params = new MapSqlParameterSource("postId", postId);
        jdbcOperations.update(sqlQuery, params);
    }

    private void saveSingleTag(long postId, Tag tag) {
        String sqlQuery = """
                INSERT INTO tags (name)
                VALUES (:name)
                """;

        SqlParameterSource params = new MapSqlParameterSource("name", tag.getName());

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcOperations.update(sqlQuery, params, keyHolder);
        long tagId = Objects.requireNonNull(keyHolder.getKey()).longValue();

        String sqlQuery2 = """
                INSERT INTO posts_tags (post_id, tag_id)
                VALUES (:postId, :tagId)
                """;

        SqlParameterSource params2 = new MapSqlParameterSource()
                .addValue("postId", postId)
                .addValue("tagId", tagId);

        jdbcOperations.update(sqlQuery2, params2);
    }

    private void updateSingleTag(long postId, Tag tag) {
        String sqlQuery = """
                UPDATE tags
                SET name = :name
                WHERE tags.id = :tagId AND posts_tags.post_id = :postId
                """;

        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", tag.getName())
                .addValue("tagId", tag.getId())
                .addValue("postId", postId);

        jdbcOperations.update(sqlQuery, params);
    }
}
