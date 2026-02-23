package ru.yandex.practicum.comments.model;

import ru.yandex.practicum.posts.model.Post;

import java.util.Objects;

public class Comment {
    private Long id;
    private String text;
    private Long postId;

    public Comment() {}

    public Comment(
                Long id,
                String text,
                Long postId) {
        this.id = id;
        this.text = text;
        this.postId = postId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Comment comment = (Comment) o;

        if (!id.equals(comment.id)) return false;
        if (!text.equals(comment.text)) return false;
        return  postId.equals(comment.postId);
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + text.hashCode();
        result = 31 * result + postId.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "Comment{" +
                "id=" + id +
                ", text='" + Objects.toString(text, "") + '"' +
                ", postId=" + postId +
                '}';
    }
}