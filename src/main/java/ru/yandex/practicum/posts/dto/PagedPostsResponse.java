package ru.yandex.practicum.posts.dto;

import lombok.*;

import java.util.List;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PagedPostsResponse {
    private List<PostPreviewDto> posts;
    private boolean hasPrev;
    private boolean hasNext;
    private int lastPage;
}
