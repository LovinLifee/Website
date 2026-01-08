package net.avuna.features;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FeatureManager {

    private final FeatureProperties featureProperties;

    public boolean isFeatureEnabled(Class<? extends Feature> featureClass) {
        return Optional.ofNullable(featureProperties
                .getEnabled()
                .getOrDefault(featureClass.getCanonicalName(), false)).orElseThrow(IllegalAccessError::new);
    }

    public boolean isFeatureEnabled(Feature feature) {
        return isFeatureEnabled(feature.getClass());
    }
}
