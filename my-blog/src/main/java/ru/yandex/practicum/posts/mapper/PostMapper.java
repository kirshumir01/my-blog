package ru.yandex.practicum.posts.mapper;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.posts.dto.PagedPostsResponse;
import ru.yandex.practicum.posts.dto.PostCreateDto;
import ru.yandex.practicum.posts.dto.PostDto;
import ru.yandex.practicum.posts.dto.PostPreviewDto;
import ru.yandex.practicum.posts.model.Post;
import ru.yandex.practicum.tags.mapper.TagMapper;

import java.util.Collections;
import java.util.List;

@Component
public class PostMapper {
    private static final int POST_PREVIEW_LENGTH = 128;

    public static Post toPost(PostCreateDto dto) {
        return Post.builder()
                .title(dto.getTitle())
                .text(dto.getText())
                .tags(TagMapper.toTags(dto.getTags()))
                .build();
    }

    public static PostDto toPostDto(Post post) {
        return PostDto.builder()
                .id(post.getId())
                .title(post.getTitle())
                .text(post.getText())
                .tags(TagMapper.toTagNames(post.getTags()))
                .likesCount(post.getLikesCount())
                .commentsCount(post.getCommentsCount())
                .build();
    }

    public static PostPreviewDto toPostPreviewDto(Post post) {
        return PostPreviewDto.builder()
                .id(post.getId())
                .title(post.getTitle())
                .text(trimPostText(post.getText()))
                .tags(TagMapper.toTagNames(post.getTags()))
                .likesCount(post.getLikesCount())
                .commentsCount(post.getCommentsCount())
                .build();
    }

    public static List<PostPreviewDto> toPostPreviewDtoList(List<Post> posts) {
        if (posts == null) {
            return Collections.emptyList();
        }

        return posts.stream()
                .map(PostMapper::toPostPreviewDto)
                .toList();
    }

    public static PagedPostsResponse toPagedPostResponse(
            List<Post> posts,
            boolean hasPrev,
            boolean hasNext,
            int lastPage) {

        return PagedPostsResponse.builder()
                .posts(toPostPreviewDtoList(posts))
                .hasPrev(hasPrev)
                .hasNext(hasNext)
                .lastPage(lastPage)
                .build();
    }

    private static String trimPostText(String text) {
        if (text == null) {
            return null;
        }

        if (text.length() <= POST_PREVIEW_LENGTH) {
            return text;
        }

        return text.substring(0, POST_PREVIEW_LENGTH) + "...";
    }
}