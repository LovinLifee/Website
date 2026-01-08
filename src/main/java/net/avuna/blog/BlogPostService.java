package net.avuna.blog;

import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import lombok.RequiredArgsConstructor;
import net.avuna.blog.subscribers.SubscriberManager;
import org.jspecify.annotations.NullMarked;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@NullMarked
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BlogPostService {

    private final BlogPostRepository repository;
    private final SubscriberManager subscriberManager;
    private final BlogPostMapperImpl mapper;

    @Value("${spring.application.domain}")
    private String domain;

    private final Parser markdownParser = Parser.builder().build();
    private final HtmlRenderer markdownRenderer = HtmlRenderer.builder().build();

    public static List<String> parseTags(String tags) {
        if(tags.isBlank()) {
            return List.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public String renderHTML(BlogPost postEntity) {
        BlogPostDTO post = mapper.blogPostToDTO(postEntity);
        return switch(postEntity.getFormat()) {
            case MARKDOWN -> markdownRenderer.render(markdownParser.parse(post.getContent()));
            case HTML -> post.getContent();
        };
    }

    public static BlogContentFormat parseBlogFormat(String format) {
        try {
            return BlogContentFormat.valueOf(format.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return BlogContentFormat.MARKDOWN;
        }
    }

    public Set<BlogPostDTO> getLatest(String tag, int limit) {
        limit = Math.min(limit, 50); //clamp limit to 100
        Set<BlogPostDTO> latest = new HashSet<>();
        if(tag == null || tag.isBlank()) {
            var page = PageRequest.of(0, limit, Sort.by("createdAt").descending());
            var all = findAll(page).map(mapper::blogPostToDTO).toList();
            latest.addAll(all);
        } else {
            var fromTag = findByTags(tag).stream().map(mapper::blogPostToDTO).toList();
            latest.addAll(fromTag);
        }
        return latest;
    }

    public Page<BlogPost> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public List<BlogPost> findByTags(String tag) {
        return repository.findByTags(tag);
    }

    public Optional<BlogPost> findBySlug(String slug) {
        return repository.findBySlug(slug);
    }

    public BlogPost save(BlogPost blogPost) {
        subscriberManager.post(mapper.blogPostToDTO(blogPost));
        return repository.save(blogPost);
    }

    public Set<String> getTags() {
        Set<String> tags = new HashSet<>();
        repository.findAll().forEach(blogPost -> tags.addAll(blogPost.getTags()));
        return tags;
    }
}
