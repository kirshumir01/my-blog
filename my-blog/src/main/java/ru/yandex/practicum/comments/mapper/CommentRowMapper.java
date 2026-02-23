package ru.yandex.practicum.comments.mapper;

import org.springframework.jdbc.core.RowMapper;
import ru.yandex.practicum.comments.model.Comment;
import ru.yandex.practicum.posts.model.Post;

import java.sql.ResultSet;
import java.sql.SQLException;

public class CommentRowMapper implements RowMapper<Comment> {

    @Override
    public Comment mapRow(ResultSet rs, int rowNum) throws SQLException {
        return Comment.builder()
                .id(rs.getLong("id"))
                .text(rs.getString("text"))
                .post(Post.builder()
                        .id(rs.getLong("post_id"))
                        .build())
                .build();
    }
}
