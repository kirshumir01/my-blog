package ru.yandex.practicum.posts.mapper;

import org.springframework.jdbc.core.RowMapper;
import ru.yandex.practicum.posts.model.Post;

import java.sql.ResultSet;
import java.sql.SQLException;

public class PostWithoutTagsRowMapper implements RowMapper<Post> {

    @Override
    public Post mapRow(ResultSet rs, int rowNum) throws SQLException {
        return Post.builder()
                .id(rs.getLong("id"))
                .title(rs.getString("title"))
                .text(rs.getString("text"))
                .likesCount(rs.getInt("likes_count"))
                .commentsCount(rs.getInt("comments_count"))
                .build();
    }
}