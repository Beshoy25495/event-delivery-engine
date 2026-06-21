package com.bwagih.deliveryframework.starter;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;

/**
 * DeliveryFrameworkAutoConfiguration
 *
 * Spring Boot auto-configuration entry point for the delivery framework.
 *
 * When the framework is used as a library (added as a Maven/Gradle dependency),
 * Spring Boot discovers this class through:
 *
 *   META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
 *
 * This triggers a component scan of the entire framework package so all
 * services, repositories, and jobs are registered automatically.
 * The consuming application needs zero @Import or @ComponentScan changes.
 *
 * Configuration properties (delivery.*) are bound and validated at startup.
 * If a required property is missing the application will fail fast with a
 * clear error message rather than failing silently at runtime.
 */
@AutoConfiguration
@EnableConfigurationProperties(DeliveryFrameworkProperties.class)
@ComponentScan(basePackages = "com.bwagih.deliveryframework")
public class DeliveryFrameworkAutoConfiguration {

    /*
     * Individual @Bean definitions will be added here as modules are built.
     * For example: WebClient, RetryPolicy, SignatureGenerator.
     *
     * Keeping this class minimal on purpose – beans live in their own
     * @Configuration classes inside each module's config sub-package.
     * This class is the single discovery anchor, nothing more.
     */
}
