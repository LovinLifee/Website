package net.avuna.blog;

import org.jspecify.annotations.NullMarked;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

@NullMarked
public interface BlogPostRepository extends JpaRepository<BlogPost, Integer> {

    List<BlogPost> findByTags(String tag);
    Optional<BlogPost> findBySlug(String slug);
    Page<BlogPost> findAll(Pageable pageable);

}
