package ru.yandex.practicum.tags.repository;

import ru.yandex.practicum.tags.model.Tag;

import java.util.List;

public interface TagRepository {

    List<Tag> saveTagsByPostId(long postId, List<Tag> tags);

    List<Tag> updateTagsByPostId(long postId, List<Tag> tags);

    List<Tag> getTagsByPostId(long postId);

    void deleteTagsByPostId(long postId);
}