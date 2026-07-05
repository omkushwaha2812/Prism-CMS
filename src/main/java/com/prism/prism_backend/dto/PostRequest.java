package com.prism.prism_backend.dto;

import lombok.Data;
@Data
public class PostRequest {
    private String title, content, excerpt, coverImageUrl, status, tags;
}