package ru.yandex.practicum.files.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.exception.NotFoundException;
import ru.yandex.practicum.exception.UnsupportedFileFormatException;
import ru.yandex.practicum.files.repository.FileRepository;
import ru.yandex.practicum.posts.model.Post;
import ru.yandex.practicum.posts.repository.PostRepository;

import java.io.IOException;

@Service
public class FileServiceImpl implements FileService {

    private final FileRepository fileRepository;
    private final PostRepository postRepository;

    public FileServiceImpl(FileRepository fileRepository, PostRepository postRepository) {
        this.fileRepository = fileRepository;
        this.postRepository = postRepository;
    }

    @Override
    @Transactional
    public void updatePostImage(Long postId, MultipartFile imageFile) {
        Post post = postRepository.findPostById(postId).orElseThrow(
                () -> new NotFoundException(String.format("Post not found by id = %d", postId)));

        try {
            fileRepository.updateImage(postId, imageFile.getBytes());
        } catch (IOException e) {
            throw new UnsupportedFileFormatException("Unsupported file format");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] getImageByPostId(Long postId) {
        return fileRepository.getImage(postId);
    }
}
