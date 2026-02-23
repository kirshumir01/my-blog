package ru.yandex.practicum.files.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

@Repository
public class FileRepositoryImpl implements FileRepository {
    private final NamedParameterJdbcOperations jdbcOperations;

    public FileRepositoryImpl(NamedParameterJdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public void updateImage(long postId, byte[] image) {
        SqlParameterSource params = new MapSqlParameterSource()
                .addValue("image", image)
                .addValue("postId", postId);

        String updateSql = """
                UPDATE images
                SET image = :image
                WHERE post_id = :postId
                """;

        int updatedRows = jdbcOperations.update(updateSql, params);

        if (updatedRows == 0) {
            String insertSql = """
                    INSERT INTO images (image, post_id)
                    VALUES (:image, :postId)
                    """;
            jdbcOperations.update(insertSql, params);
        }
    }

    @Override
    public byte[] getImage(long postId) {
        String sqlQuery = """
                SELECT image
                FROM images
                WHERE post_id = :postId
                """;

        SqlParameterSource params = new MapSqlParameterSource("postId", postId);

        return jdbcOperations.queryForObject(sqlQuery, params, byte[].class);
    }
}
