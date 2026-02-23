package ru.yandex.practicum.posts.model;

import java.util.List;
import java.util.Objects;

public class Post {
    private Long id;
    private String title;
    private String text;
    private List<String> tags;
    private Integer likesCount;
    private Integer commentsCount;

    public Post() {}

    public Post(Long id,
                String title,
                String text,
                List<String> tags,
                Integer likesCount,
                Integer commentsCount) {
        this.id = id;
        this.title = title;
        this.text = text;
        this.tags = tags;
        this.likesCount = likesCount;
        this.commentsCount = commentsCount;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public Integer getLikesCount() { return likesCount; }
    public void setLikesCount(Integer likesCount) { this.likesCount = likesCount; }

    public Integer getCommentsCount() { return commentsCount; }
    public void setCommentsCount(Integer commentsCount) { this.commentsCount = commentsCount; }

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
