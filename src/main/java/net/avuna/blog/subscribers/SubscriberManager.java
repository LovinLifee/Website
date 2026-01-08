package net.avuna.blog.features.subscribers;

import lombok.RequiredArgsConstructor;
import net.avuna.blog.features.Feature;
import net.avuna.blog.BlogPostDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SubscriberManager {

    private final Set<BlogPostSubscriber> subscribers;

    public void post(BlogPostDTO post) {
        subscribers.stream()
                .filter(Feature::isEnabled)
                .forEach(subscriber -> subscriber.post(post));
    }
}