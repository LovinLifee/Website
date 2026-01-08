package net.avuna.blog;

import lombok.Builder;
import lombok.Value;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for {@link BlogPost}
 */
@Value
@Builder
public class BlogPostDTO implements Serializable {
    String title;
    String slug;
    String content;
    String description;
    List<String> tags;
    String createdAt;
}