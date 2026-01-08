package net.avuna.blog.subscribers;

import net.avuna.features.Feature;
import net.avuna.blog.BlogPostDTO;

public interface BlogPostSubscriber extends Feature {
    void post(BlogPostDTO post);
}
