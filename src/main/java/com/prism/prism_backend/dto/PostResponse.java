package com.prism.prism_backend.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;
@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class PostResponse {
    private UUID id;
    private String title, slug, content, excerpt, coverImageUrl, status, tags, authorUsername;
    private LocalDateTime createdAt, updatedAt;
}