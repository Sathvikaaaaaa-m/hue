package com.hue.huepro.controller;

import com.hue.huepro.dto.request.SavePostRequest;
import com.hue.huepro.dto.response.BoardImageResponse;
import com.hue.huepro.dto.response.PostResponse;
import com.hue.huepro.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public List<PostResponse> feed(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "24") int size) {
        return postService.getFeed(page, size);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostResponse> create(@RequestParam("file") MultipartFile file,
                                               @RequestParam(value = "caption", required = false) String caption,
                                               Authentication authentication) {
        PostResponse post = postService.create(userId(authentication), file, caption);
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, Authentication authentication) {
        postService.delete(id, userId(authentication));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/save")
    public ResponseEntity<BoardImageResponse> saveToBoard(@PathVariable UUID id,
                                                          @Valid @RequestBody SavePostRequest request,
                                                          Authentication authentication) {
        BoardImageResponse image = postService.saveToBoard(id, request.getBoardId(), userId(authentication));
        return ResponseEntity.status(HttpStatus.CREATED).body(image);
    }

    private UUID userId(Authentication authentication) {
        return (UUID) authentication.getPrincipal();
    }
}