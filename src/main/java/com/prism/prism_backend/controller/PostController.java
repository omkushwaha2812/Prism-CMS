package com.prism.prism_backend.controller;

import com.prism.prism_backend.dto.*;
import com.prism.prism_backend.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController @RequestMapping("/api/posts") @RequiredArgsConstructor
public class PostController {
    private final PostService postService;

    @GetMapping
    public ResponseEntity<Page<PostSummary>> getPublished(
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="6") int size) {
        return ResponseEntity.ok(postService.getPublishedPosts(page,size));
    }
    @GetMapping("/{slug}")
    public ResponseEntity<PostResponse> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(postService.getPostBySlug(slug));
    }
    @GetMapping("/admin/all")
    public ResponseEntity<Page<PostSummary>> getAll(
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size) {
        return ResponseEntity.ok(postService.getAllPosts(page,size));
    }
    @PostMapping
    public ResponseEntity<PostResponse> create(@RequestBody PostRequest req,
                                               @AuthenticationPrincipal UserDetails u) {
        return ResponseEntity.ok(postService.createPost(req,u.getUsername()));
    }
    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> update(@PathVariable UUID id, @RequestBody PostRequest req) {
        return ResponseEntity.ok(postService.updatePost(id,req));
    }
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<PostResponse> toggle(@PathVariable UUID id) {
        return ResponseEntity.ok(postService.toggleStatus(id));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable UUID id) {
        postService.deletePost(id); return ResponseEntity.ok("Deleted");
    }
}