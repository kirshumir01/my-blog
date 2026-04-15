package ru.yandex.practicum.files.repository;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.files.model.Image;

import java.util.Optional;

@Repository
public interface FileRepository extends ListCrudRepository<Image, Long> {

    Optional<Image> findByPostId(Long postId);
}