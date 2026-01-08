package net.avuna.blog;

import org.springframework.stereotype.Component;

@Component
public class BlogPostMapperImpl implements BlogPostMapper {

    @Override
    public BlogPostDTO blogPostToDTO(BlogPost blogPost) {
        return BlogPostDTO.builder()
                .title(blogPost.getTitle())
                .description(blogPost.getDescription())
                .content(blogPost.getContent())
                .slug(blogPost.getSlug())
                .tags(blogPost.getTags())
                .createdAt(blogPost.getCreatedAtDisplay())
                .build();
    }
}
