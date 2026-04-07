package ru.yandex.practicum.files.repository;

public interface FileRepository {

    void updateImage(long postId, byte[] image);

    byte[] getImage(long postId);
}