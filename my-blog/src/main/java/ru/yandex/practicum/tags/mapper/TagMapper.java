package ru.yandex.practicum.tags.mapper;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.tags.dto.TagDto;
import ru.yandex.practicum.tags.model.Tag;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class TagMapper {
    public static TagDto toTagDto(Tag tag) {
        return TagDto.builder()
                .id(tag.getId())
                .name(tag.getName())
                .build();
    }

    public static List<TagDto> toTagDtoList(List<Tag> tags) {
        if (tags == null) {
            return Collections.emptyList();
        }

        return tags.stream()
                .map(TagMapper::toTagDto)
                .collect(Collectors.toList());
    }

    public static List<Tag> toTagList(List<String> tags) {
        if (tags == null) {
            return Collections.emptyList();
        }

        return tags.stream()
                .filter(Objects::nonNull)
                .filter(tag -> !tag.trim().isEmpty())
                .map(TagMapper::toTagFromString)
                .collect(Collectors.toList());
    }

    private static Tag toTagFromString(String name) {
        return new Tag(null, name.trim());
    }
}
