package ru.yandex.practicum.comments.dto;

public class CommentCreateDto {
    private String text;
    private Long postId;

    public CommentCreateDto() {}

    public CommentCreateDto(
            String text,
            Long postId) {
        this.text = text;
        this.postId = postId;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }
}
