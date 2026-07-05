package com.prism.prism_backend.entity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity @Table(name="posts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Post {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;
    @Column(nullable=false) private String title;
    @Column(nullable=false, unique=true) private String slug;
    @Column(columnDefinition="TEXT") private String content;
    @Column(length=500) private String excerpt;
    private String coverImageUrl;
    @Column(nullable=false) private String status;
    private String tags;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="author_id")
    private User author;
    @CreationTimestamp private LocalDateTime createdAt;
    @UpdateTimestamp private LocalDateTime updatedAt;
}