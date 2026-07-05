package com.prism.prism_backend.service;

import com.prism.prism_backend.dto.*;
import com.prism.prism_backend.entity.Post;
import com.prism.prism_backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    private String generateSlug(String title) {
        String base = title.toLowerCase().replaceAll("[^a-z0-9\\s]","").trim().replaceAll("\\s+","-");
        String slug = base; int count = 1;
        while (postRepository.existsBySlug(slug)) slug = base+"-"+count++;
        return slug;
    }

    private PostResponse toResponse(Post p) {
        return PostResponse.builder().id(p.getId()).title(p.getTitle()).slug(p.getSlug())
                .content(p.getContent()).excerpt(p.getExcerpt()).coverImageUrl(p.getCoverImageUrl())
                .status(p.getStatus()).tags(p.getTags())
                .authorUsername(p.getAuthor()!=null?p.getAuthor().getUsername():"")
                .createdAt(p.getCreatedAt()).updatedAt(p.getUpdatedAt()).build();
    }

    private PostSummary toSummary(Post p) {
        return PostSummary.builder().id(p.getId()).title(p.getTitle()).slug(p.getSlug())
                .excerpt(p.getExcerpt()).coverImageUrl(p.getCoverImageUrl()).tags(p.getTags())
                .authorUsername(p.getAuthor()!=null?p.getAuthor().getUsername():"")
                .createdAt(p.getCreatedAt()).build();
    }

    public Page<PostSummary> getPublishedPosts(int page, int size) {
        return postRepository.findByStatus("PUBLISHED",
                PageRequest.of(page,size,Sort.by("createdAt").descending())).map(this::toSummary);
    }

    public PostResponse getPostBySlug(String slug) {
        return toResponse(postRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Not found")));
    }

    public Page<PostSummary> getAllPosts(int page, int size) {
        return postRepository.findAll(
                PageRequest.of(page,size,Sort.by("createdAt").descending())).map(this::toSummary);
    }

    @Transactional
    public PostResponse createPost(PostRequest req, String username) {
        var author = userRepository.findByUsername(username).orElseThrow();
        var post = Post.builder().title(req.getTitle()).slug(generateSlug(req.getTitle()))
                .content(req.getContent()).excerpt(req.getExcerpt()).coverImageUrl(req.getCoverImageUrl())
                .status(req.getStatus()!=null?req.getStatus():"DRAFT")
                .tags(req.getTags()).author(author).build();
        return toResponse(postRepository.save(post));
    }

    @Transactional
    public PostResponse updatePost(UUID id, PostRequest req) {
        var post = postRepository.findById(id).orElseThrow();
        if (req.getTitle()!=null) post.setTitle(req.getTitle());
        if (req.getContent()!=null) post.setContent(req.getContent());
        if (req.getExcerpt()!=null) post.setExcerpt(req.getExcerpt());
        if (req.getCoverImageUrl()!=null) post.setCoverImageUrl(req.getCoverImageUrl());
        if (req.getTags()!=null) post.setTags(req.getTags());
        if (req.getStatus()!=null) post.setStatus(req.getStatus());
        return toResponse(postRepository.save(post));
    }

    @Transactional
    public PostResponse toggleStatus(UUID id) {
        var post = postRepository.findById(id).orElseThrow();
        post.setStatus(post.getStatus().equals("PUBLISHED")?"DRAFT":"PUBLISHED");
        return toResponse(postRepository.save(post));
    }

    @Transactional
    public void deletePost(UUID id) { postRepository.deleteById(id); }
}