package ru.yandex.practicum.posts.dto;

import java.util.List;

public class PostUpdateDto {
    private Long id;
    private String title;
    private String text;
    private List<String> tags;

    public PostUpdateDto() {}

    public PostUpdateDto(Long id,
                String title,
                String text,
                List<String> tags,
                Integer likesCount,
                Integer commentsCount) {
        this.id = id;
        this.title = title;
        this.text = text;
        this.tags = tags;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
}
