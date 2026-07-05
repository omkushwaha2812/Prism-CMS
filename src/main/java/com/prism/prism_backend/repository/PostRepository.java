package com.prism.prism_backend.repository;

import com.prism.prism_backend.entity.Post;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface PostRepository extends JpaRepository<Post, UUID> {
    Optional<Post> findBySlug(String slug);
    Page<Post> findByStatus(String status, Pageable pageable);
    boolean existsBySlug(String slug);
}