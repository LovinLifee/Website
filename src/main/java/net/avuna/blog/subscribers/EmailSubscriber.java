package net.avuna.blog.features.subscribers;

import lombok.RequiredArgsConstructor;
import net.avuna.blog.BlogPostDTO;
import net.avuna.email.EmailHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EmailSubscriber implements BlogPostSubscriber {

    private final EmailHandler emailHandler;

    @Override
    public void post(BlogPostDTO post) {
        System.out.println("Attempting to send mass emails");
        Context context = new Context();
        final String UNSUBSCRIBE_URL = emailHandler.getDomain() + "unsubscribe?email=";
        final String POST_URL = emailHandler.getDomain() + "blog/" + post.getSlug();
        context.setVariable("post", post);
        context.setVariable("blogUrl", POST_URL);
        context.setVariable("unsubscribeUrl", UNSUBSCRIBE_URL);
        emailHandler.massSendEmail("test", "/email/blog_post_email", context);
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
