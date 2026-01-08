package net.avuna.blog;

import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.data.MutableDataSet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Controller
public class BlogController {

    private final BlogRepository repository;
    private final Parser markdownParser;
    private final HtmlRenderer markdownRenderer;

    @Autowired
    public BlogController(BlogRepository repository) {
        this.repository = repository;
        MutableDataSet options = new MutableDataSet();
        this.markdownParser = Parser.builder(options).build();
        this.markdownRenderer = HtmlRenderer.builder(options).build();
    }

    // Home page shows the latest X blog posts (default 5)
    @GetMapping("/")
    public String index(@RequestParam(name = "limit", required = false, defaultValue = "5") int limit,
                        @RequestParam(name = "tag", required = false) String tag,
                        Model model) {
        List<BlogPost> source = (tag == null || tag.isBlank()) ? repository.findAll() : repository.getByTag(tag);
        // apply limit after filtering to keep UX intuitive
        List<BlogPost> latest = source.subList(0, Math.min(limit, source.size()));
        model.addAttribute("posts", latest);
        model.addAttribute("allTags", blogService.getAllTags());
        model.addAttribute("selectedTag", tag);
        model.addAttribute("pageTitle", (tag == null || tag.isBlank()) ? "Latest posts" : ("Posts tagged '" + tag + "'"));
        return "index";
    }

    // List all posts
    @GetMapping("/blog")
    public String list(Model model) {
        model.addAttribute("posts", repository.findAll());
        model.addAttribute("pageTitle", "All posts");
        return "blog_list";
    }

    // View a single post
    @GetMapping("/blog/{id}")
    public String view(@PathVariable int id, Model model) {
        Optional<BlogPost> postOptional = repository.getById(id);
        if (postOptional.isEmpty()) {
            // simple 404 page using the list page with message
            model.addAttribute("message", "Post not found");
            model.addAttribute("posts", Collections.EMPTY_LIST);
            model.addAttribute("pageTitle", "Post not found");
            return "blog_list";
        }
        BlogPost post = postOptional.get();
        model.addAttribute("post", post);
        model.addAttribute("pageTitle", post.getTitle());
        String contentHtml;
        if (post.getFormat() == BlogPost.ContentFormat.MARKDOWN) {
            contentHtml = markdownRenderer.render(markdownParser.parse(post.getContent()));
        } else {
            contentHtml = post.getContent();
        }
        model.addAttribute("contentHtml", contentHtml);
        return "blog";
    }

    // Show editor for a new post
    @GetMapping("/blog/new")
    @PreAuthorize("isAuthenticated()")
    public String newPostForm(Model model) {
        model.addAttribute("pageTitle", "New Post");
        return "new_post";
    }

    // Create a new post
    @PostMapping("/blog")
    @PreAuthorize("isAuthenticated()")
    public String createPost(@RequestParam String title,
                             @RequestParam String content,
                             @RequestParam(name = "author", required = false, defaultValue = "Admin") String author,
                             @RequestParam(name = "tags", required = false) String tags,
                             @RequestParam(name = "format", required = false, defaultValue = "MARKDOWN") String format) {
        List<String> tagList = parseTags(tags);
        BlogPost.ContentFormat f = parseFormat(format);
        BlogPost created = blogService.create(title, content, author, tagList, f);
        BlogPost created = repository.save(new BlogPost(title, content, author, tagList, f));
        return "redirect:/blog/" + created.getId();
    }

    private static List<String> parseTags(String tags) {
        if (tags == null || tags.isBlank()) return new ArrayList<>();
        String[] parts = tags.split(",");
        List<String> out = new ArrayList<>();
        for (String p : parts) {
            String s = p.trim();
            if (!s.isEmpty()) {
                out.add(s);
            }
        }
        return out;
    }

    private static BlogPost.ContentFormat parseFormat(String format) {
        if (format == null) return BlogPost.ContentFormat.MARKDOWN;
        try {
            return BlogPost.ContentFormat.valueOf(format.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return BlogPost.ContentFormat.MARKDOWN;
        }
    }
}