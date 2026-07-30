package com.aijobhunter.common.secrets;

import java.util.Optional;

/**
 * Abstraction over secret storage (env, vault, cloud SM).
 * Application code must not hard-code secrets; resolve via this port.
 */
public interface SecretsManager {

    /**
     * Required secret; throws if missing or blank.
     */
    String require(String name);

    /**
     * Optional secret.
     */
    Optional<String> optional(String name);

    default String requireOr(String name, String fallbackWhenBlank) {
        return optional(name).filter(s -> !s.isBlank()).orElse(fallbackWhenBlank);
    }
}
