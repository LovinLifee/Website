package net.avuna.blog;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.proxy.HibernateProxy;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class BlogPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, unique = true, length = 200)
    private String slug;
    private String content;
    private String description;

    @ElementCollection
    private List<String> tags;

    private LocalDateTime createdAt;
    private BlogContentFormat format = BlogContentFormat.MARKDOWN;

    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public BlogPost(String title, String content, String description, LocalDateTime createdAt, List<String> tags, BlogContentFormat format) {
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
        this.description = description;
        if (tags == null) {
            this.tags = new ArrayList<>();
        } else {
            List<String> copy = new ArrayList<>();
            for (String t : tags) {
                if (t != null) {
                    String trimmed = t.trim();
                    if (!trimmed.isEmpty()) {
                        copy.add(trimmed);
                    }
                }
            }
            this.tags = copy;
        }
        this.format = (format == null) ? BlogContentFormat.MARKDOWN : format;
    }

    //TODO: What if 2 slugs are the same?
    @PrePersist
    @PostConstruct
    private void generateSlug() {
        if(slug == null || slug.isBlank()) {
            this.slug = titleToSlug(this.title);
        }
    }

    private static String titleToSlug(String title) {
        return title
                .trim()
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-");
    }

    public String getCreatedAtDisplay() {
        return createdAt.format(dateFormatter);
    }

    public List<String> getTags() {
        return Collections.unmodifiableList(tags);
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> oEffectiveClass = o instanceof HibernateProxy ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) return false;
        BlogPost blogPost = (BlogPost) o;
        return getId() != null && Objects.equals(getId(), blogPost.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode() : getClass().hashCode();
    }
}