package com.aijobhunter.common.secrets;

import java.util.Optional;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Resolves secrets from the Spring {@link Environment} (env vars, system properties, config).
 * No secret values are embedded in this class.
 */
@Component
public class EnvironmentSecretsManager implements SecretsManager {

    private final Environment environment;

    public EnvironmentSecretsManager(Environment environment) {
        this.environment = environment;
    }

    @Override
    public String require(String name) {
        return optional(name)
                .filter(s -> !s.isBlank())
                .orElseThrow(() -> new IllegalStateException(
                        "Required secret '" + name + "' is missing or blank. "
                                + "Set the corresponding environment variable."));
    }

    @Override
    public Optional<String> optional(String name) {
        return Optional.ofNullable(environment.getProperty(name)).map(String::trim);
    }
}
