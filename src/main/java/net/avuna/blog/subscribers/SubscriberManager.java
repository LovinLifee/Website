package net.avuna.blog.subscribers;

import lombok.RequiredArgsConstructor;
import net.avuna.blog.BlogPostDTO;
import net.avuna.features.FeatureManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SubscriberManager {

    private final FeatureManager featureManager;
    private final Set<BlogPostSubscriber> subscribers;

    public void post(BlogPostDTO post) {
        subscribers.stream()
                .filter(subscriber -> featureManager.isFeatureEnabled(subscriber.getClass()))
                .forEach(subscriber -> subscriber.post(post));
    }
}