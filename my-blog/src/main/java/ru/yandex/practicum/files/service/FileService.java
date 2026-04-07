package ru.yandex.practicum.files.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    public void updatePostImage(Long postId, MultipartFile imageFile);

    public byte[] getImageByPostId(Long postId);
}
