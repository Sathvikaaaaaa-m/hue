package com.hue.huepro.service;

import com.hue.huepro.dto.request.BoardImageRequest;
import com.hue.huepro.dto.response.BoardImageResponse;
import com.hue.huepro.dto.response.PostResponse;
import com.hue.huepro.entity.BoardImage.ImageSource;
import com.hue.huepro.entity.Post;
import com.hue.huepro.entity.User;
import com.hue.huepro.exception.BadRequestException;
import com.hue.huepro.exception.FeatureDisabledException;
import com.hue.huepro.exception.RateLimitException;
import com.hue.huepro.exception.ResourceNotFoundException;
import com.hue.huepro.repository.BoardImageRepository;
import com.hue.huepro.repository.PostRepository;
import com.hue.huepro.repository.UserRepository;
import com.hue.huepro.storage.ImageProcessor;
import com.hue.huepro.storage.ImageStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PostService {

    private static final String BOARD_IMAGE_PREFIX = "post-";
    private static final int UPLOADS_PER_HOUR = 20;
    private static final int MAX_CAPTION = 300;

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final BoardImageRepository boardImageRepository;
    private final BoardImageService boardImageService;
    private final ImageProcessor imageProcessor;
    private final ImageStorage imageStorage;
    private final boolean uploadsEnabled;

    public PostService(PostRepository postRepository,
                       UserRepository userRepository,
                       BoardImageRepository boardImageRepository,
                       BoardImageService boardImageService,
                       ImageProcessor imageProcessor,
                       ImageStorage imageStorage,
                       @Value("${app.uploads.enabled}") boolean uploadsEnabled) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.boardImageRepository = boardImageRepository;
        this.boardImageService = boardImageService;
        this.imageProcessor = imageProcessor;
        this.imageStorage = imageStorage;
        this.uploadsEnabled = uploadsEnabled;
    }

    @Transactional(readOnly = true)
    public List<PostResponse> getFeed(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);

        return postRepository.findFeed(PageRequest.of(safePage, safeSize))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public PostResponse create(UUID userId, MultipartFile file, String rawCaption) {
        if (!uploadsEnabled) {
            throw new FeatureDisabledException(
                    "Uploads are turned off on this demo. You can still save images from Unsplash and from other posts.");
        }

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Choose an image to upload.");
        }

        String caption = rawCaption == null ? null : rawCaption.trim();
        if (caption != null && caption.isEmpty()) {
            caption = null;
        }
        if (caption != null && caption.length() > MAX_CAPTION) {
            throw new BadRequestException("Captions can be up to " + MAX_CAPTION + " characters.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        long recent = postRepository.countByAuthorIdAndCreatedAtAfter(userId, LocalDateTime.now().minusHours(1));
        if (recent >= UPLOADS_PER_HOUR) {
            throw new RateLimitException("You can post up to " + UPLOADS_PER_HOUR + " images per hour. Try again later.");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("Could not read the upload.");
        }

        ImageProcessor.Processed processed = imageProcessor.process(bytes);
        ImageStorage.StoredImage stored = imageStorage.store(processed.bytes(), processed.extension());

        try {
            Post post = Post.builder()
                    .author(user)
                    .caption(caption)
                    .imageKey(stored.key())
                    .imageUrl(stored.url())
                    .width(processed.width())
                    .height(processed.height())
                    .color(processed.color())
                    .build();
            return toResponse(postRepository.saveAndFlush(post));
        } catch (RuntimeException e) {
            imageStorage.delete(stored.key()); // do not leave an orphan file behind
            throw e;
        }
    }

    
    @Transactional
    public void delete(UUID postId, UUID userId) {
    Post post = findPost(postId);

    if (!post.getAuthor().getId().equals(userId)) {
        throw new SecurityException("Access denied");
    }

    String imageKey = post.getImageKey();

    boardImageRepository.deleteByExternalIdAndSource(
            BOARD_IMAGE_PREFIX + postId,
            ImageSource.UPLOAD
    );

    postRepository.delete(post);

    TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    imageStorage.delete(imageKey);
                }
            }
    );
    }

    // Builds the board image from the stored post, so the client never supplies the URL
    @Transactional
    public BoardImageResponse saveToBoard(UUID postId, UUID boardId, UUID userId) {
        Post post = findPost(postId);

        BoardImageRequest request = new BoardImageRequest();
        request.setExternalId(BOARD_IMAGE_PREFIX + post.getId());
        request.setImageUrl(post.getImageUrl());
        request.setThumbUrl(post.getImageUrl());
        request.setAltText(post.getCaption());
        request.setColor(post.getColor());
        request.setSource(ImageSource.UPLOAD);
        request.setWidth((float) post.getWidth());
        request.setHeight((float) post.getHeight());

        return boardImageService.addImage(boardId, request, userId);
    }

    private Post findPost(UUID postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
    }

    private PostResponse toResponse(Post post) {
        return PostResponse.builder()
                .id(post.getId())
                .caption(post.getCaption())
                .imageUrl(post.getImageUrl())
                .width(post.getWidth())
                .height(post.getHeight())
                .color(post.getColor())
                .username(post.getAuthor().getUsername())
                .createdAt(post.getCreatedAt())
                .build();
    }
}