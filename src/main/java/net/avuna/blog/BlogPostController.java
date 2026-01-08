package net.avuna.blog;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BlogPostController {

    private final BlogPostService service;

    @GetMapping("/")
    public String index(@RequestParam(name = "limit", required = false, defaultValue = "5") int limit,
                        @RequestParam(name = "tag", required = false) String tag,
                        Model model) {

        Set<BlogPostDTO> latest = service.getLatest(tag, limit);
        model.addAttribute("posts", latest.stream().toList());
        model.addAttribute("allTags", service.getTags());
        model.addAttribute("selectedTag", tag);
        model.addAttribute("pageTitle", (tag == null || tag.isBlank()) ? "Latest posts" : ("Posts tagged '" + tag + "'"));
        return "index";
    }

    // List all posts
    @GetMapping("/blog")
    public String list(@RequestParam(name = "limit", required = false, defaultValue = "5") int limit, Model model) {
        var page = PageRequest.of(0, limit, Sort.by("createdAt").descending());
        model.addAttribute("posts", service.findAll(page));
        model.addAttribute("pageTitle", "All posts");
        return "/blog/blog_list";
    }

    // View a single post
    @GetMapping("/blog/{slug}")
    public String view(@PathVariable String slug, Model model) {
        Optional<BlogPost> postOptional = service.findBySlug(slug);
        if (postOptional.isEmpty()) {
            // simple 404 page using the list page with message
            model.addAttribute("message", "Post not found");
            model.addAttribute("posts", Collections.EMPTY_LIST);
            model.addAttribute("pageTitle", "Post not found");
            return "/blog/blog_list";
        }
        BlogPost post = postOptional.get();
        model.addAttribute("post", post);
        model.addAttribute("pageTitle", post.getTitle());
        String contentHtml = service.renderHTML(post);
        model.addAttribute("contentHtml", contentHtml);
        return "/blog/blog";
    }

    // Show editor for a new post
    @GetMapping("/blog/new")
    @PreAuthorize("isAuthenticated()")
    public String newPostForm(Model model) {
        model.addAttribute("pageTitle", "New Post");
        return "/blog/new_post";
    }

    // Create a new post
    @PostMapping("/blog")
    @PreAuthorize("isAuthenticated()")
    public String createPost(@RequestParam String title,
                             @RequestParam String content,
                             @RequestParam(name = "description", required = true) String description,
                             @RequestParam(name = "tags", required = true) String tags,
                             @RequestParam(name = "format", required = false, defaultValue = "MARKDOWN") String format) {
        List<String> tagList = BlogPostService.parseTags(tags);
        BlogContentFormat blogFormat = BlogPostService.parseBlogFormat(format);
        BlogPost created = service.save(new BlogPost(title, content, description, LocalDateTime.now(), tagList, blogFormat));
        return "redirect:/blog/" + created.getSlug();
    }
}