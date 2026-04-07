package ru.yandex.practicum.posts.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Builder
@Getter
@Setter
public class PagedPostsResponse {
    private List<PostPreviewDto> posts;
    private boolean hasPrev;
    private boolean hasNext;
    private int lastPage;

    public PagedPostsResponse(
            List<PostPreviewDto> posts,
            boolean hasPrev,
            boolean hasNext,
            int lastPage) {
        this.posts = posts;
        this.hasPrev = hasPrev;
        this.hasNext = hasNext;
        this.lastPage = lastPage;
    }
}
