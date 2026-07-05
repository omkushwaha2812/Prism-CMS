package com.prism.prism_backend.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;
@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class PostSummary {
    private UUID id;
    private String title, slug, excerpt, coverImageUrl, tags, authorUsername;
    private LocalDateTime createdAt;
}