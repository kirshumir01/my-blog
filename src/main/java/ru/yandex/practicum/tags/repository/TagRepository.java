package ru.yandex.practicum.tags.repository;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.tags.model.Tag;

@Repository
public interface TagRepository extends ListCrudRepository<Tag, Long>, TagRepositoryCustom {
}