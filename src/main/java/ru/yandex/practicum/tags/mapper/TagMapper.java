package ru.yandex.practicum.tags.mapper;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.tags.model.Tag;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class TagMapper {

    public static List<String> toTagNames(List<Tag> tags) {
        if (tags == null) {
            return Collections.emptyList();
        }
        return tags.stream()
                .map(Tag::getName)
                .collect(Collectors.toList());
    }
}
