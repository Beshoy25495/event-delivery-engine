package com.bwagih.deliveryframework.infrastructure.security;

import org.springframework.context.annotation.Configuration;

/**
 * SecurityConfig
 *
 * Spring configuration for the security module.
 *
 * All security beans (SignatureGenerator, SignatureVerifier, SecretResolver)
 * are auto-detected via @Component.
 *
 * HMAC signing is wired into WebhookChannel directly.
 * It is conditional: if delivery.security.enabled=false or the endpoint
 * has no secret configured, the X-Delivery-Signature header is omitted
 * and delivery proceeds unsigned.
 *
 * This class is the correct place to add security-specific beans in the future.
 * For example:
 *   - A KMS-backed SecretResolver for encrypted secrets.
 *   - A secret rotation scheduler.
 *   - An inbound webhook verification filter for receiver-side use.
 *
 * Configurable properties (application.properties):
 *   delivery.security.enabled   (default: true)
 *   delivery.security.algorithm (default: HMAC_SHA256)
 */
@Configuration
public class SecurityConfig {
}
