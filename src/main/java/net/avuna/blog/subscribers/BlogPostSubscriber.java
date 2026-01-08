package net.avuna.blog.features.subscribers;

import net.avuna.blog.features.Feature;
import net.avuna.blog.BlogPostDTO;

public interface BlogPostSubscriber extends Feature {
    void post(BlogPostDTO post);
}
