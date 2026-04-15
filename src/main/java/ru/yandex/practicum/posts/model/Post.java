package ru.yandex.practicum.posts.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import ru.yandex.practicum.tags.model.Tag;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Table("POSTS")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Post {
    @Id
    private Long id;
    private String title;
    private String text;
    @Transient
    @Builder.Default
    private List<Tag> tags = new ArrayList<>();
    @Builder.Default
    @Column("LIKES_COUNT")
    private Integer likesCount = 0;
    @Transient
    @Builder.Default
    private Integer commentsCount = 0;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Post post = (Post) o;

        if (!id.equals(post.id)) return false;
        if (!title.equals(post.title)) return false;
        if (!text.equals(post.text)) return false;
        if (!tags.equals(post.tags)) return false;
        if (!likesCount.equals(post.likesCount)) return false;
        return commentsCount.equals(post.commentsCount);
    }

    @Override
    public int hashCode() {
        int result = id.hashCode();
        result = 31 * result + title.hashCode();
        result = 31 * result + text.hashCode();
        result = 31 * result + tags.hashCode();
        result = 31 * result + likesCount.hashCode();
        result = 31 * result + commentsCount.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "Post{" +
                "id=" + id +
                ", title='" + Objects.toString(title, "") + '"' +
                ", text='" + Objects.toString(text, "") + '"' +
                ", tags=" + Objects.toString(tags, "[]") +
                ", likesCount=" + Objects.toString(likesCount, "0") +
                ", commentsCount=" + Objects.toString(commentsCount, "0") +
                '}';
    }
}
