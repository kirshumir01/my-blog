package ru.yandex.practicum.tags.repository;

import ru.yandex.practicum.tags.model.Tag;

import java.util.List;

public interface TagRepositoryCustom {
    List<Tag> saveTagsByPostId(long postId, List<String> tags);

    List<Tag> updateTagsByPostId(long postId, List<String> tagNames);
}
