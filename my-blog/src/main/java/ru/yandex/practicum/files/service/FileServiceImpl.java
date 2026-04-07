package ru.yandex.practicum.files.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.exception.FileSizeLimitExceededException;
import ru.yandex.practicum.exception.InvalidFileException;
import ru.yandex.practicum.exception.NotFoundException;
import ru.yandex.practicum.exception.UnsupportedFileFormatException;
import ru.yandex.practicum.files.repository.FileRepository;
import ru.yandex.practicum.posts.repository.PostRepository;

import java.io.IOException;
import java.util.Set;

@Service
public class FileServiceImpl implements FileService {

    private final FileRepository fileRepository;
    private final PostRepository postRepository;

    private final static long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/jpg"
    );

    public FileServiceImpl(FileRepository fileRepository, PostRepository postRepository) {
        this.fileRepository = fileRepository;
        this.postRepository = postRepository;
    }

    @Override
    @Transactional
    public void updatePostImage(Long postId, MultipartFile imageFile) {
        postRepository.findPostById(postId).orElseThrow(
                () -> new NotFoundException(String.format("Post not found by id = %d", postId)));

        if (imageFile == null || imageFile.isEmpty()) {
            throw new InvalidFileException("File is empty or null");
        }

        long fileSize = imageFile.getSize();
        if (fileSize > MAX_FILE_SIZE) {
            throw new FileSizeLimitExceededException(
                    String.format("File size %d bytes exceeds maximum allowed size of %d bytes (5 MB)", fileSize, MAX_FILE_SIZE)
            );
        }

        String contentType = imageFile.getContentType();
        if (contentType == null) {
            throw new UnsupportedFileFormatException("Content type is not defined");
        }
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new UnsupportedFileFormatException(
                    String.format("Unsupported file type: %s. Allowed types: %s", contentType, ALLOWED_CONTENT_TYPES)
            );
        }

        String originalFilename = imageFile.getOriginalFilename();
        if (originalFilename == null || !hasAllowedExtension(originalFilename)) {
            throw new UnsupportedFileFormatException(
                    "Invalid file extension. Allowed extensions: .jpg, .jpeg, .png"
            );
        }

        try {
            fileRepository.updateImage(postId, imageFile.getBytes());
        } catch (IOException e) {
            throw new UnsupportedFileFormatException("Error processing file: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] getImageByPostId(Long postId) {
        byte[] imageData = fileRepository.getImage(postId);

        if (imageData == null || imageData.length == 0) {
            throw new NotFoundException(String.format("Image not found for post id = %d", postId));
        }

        return imageData;
    }

    private boolean hasAllowedExtension(String filename) {
        String lowerCaseName = filename.toLowerCase();
        return lowerCaseName.endsWith(".jpg") ||
                lowerCaseName.endsWith(".jpeg") ||
                lowerCaseName.endsWith(".png");
    }
}