package net.avuna.blog.features;

import io.avaje.config.Config;
import io.avaje.config.Configuration;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FeatureManager {

    private final Configuration config = Config.forPath("test.toml");

    public boolean isFeatureEnabled(Class<? extends Feature> featureClass) {
        final String featureConfigKey = "features." + featureClass.getSimpleName().toLowerCase();
        System.out.println(featureConfigKey);
        return config.enabled(featureConfigKey, false);
    }
}
