package net.avuna.features;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.features")
public class FeatureProperties {

    private final Map<String, Boolean> enabled = new HashMap<>();
}