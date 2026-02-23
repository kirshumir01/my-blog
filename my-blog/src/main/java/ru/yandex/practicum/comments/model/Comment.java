package ru.yandex.practicum.comments.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import ru.yandex.practicum.posts.model.Post;

import java.util.Objects;

@Builder
@Getter
@Setter
public class Comment {
    private Long id;
    private String text;
    private Post post;

    public Comment(
                Long id,
                String text,
                Post post) {
        this.id = id;
        this.text = text;
        this.post = post;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Comment comment = (Comment) o;

        if (!id.equals(comment.id)) return false;
        if (!text.equals(comment.text)) return false;
        return  post.equals(comment.post);
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + text.hashCode();
        result = 31 * result + post.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "Comment{" +
                "id=" + id +
                ", text='" + Objects.toString(text, "") + '"' +
                ", Post{" +
                    "id=" + post.getId() +
                    ", title='" + Objects.toString(post.getTitle(), "") + '"' +
                    ", text='" + Objects.toString(post.getText(), "") + '"' +
                    ", tags=" + Objects.toString(post.getTags(), "[]") +
                    ", likesCount=" + Objects.toString(post.getLikesCount(), "0") +
                    ", commentsCount=" + Objects.toString(post.getCommentsCount(), "0") +
                    '}' +
                '}';
    }
}