package com.bwagih.deliveryframework.infrastructure.webclient;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * WebClientFactory
 *
 * Builds WebClient instances with configurable per-call timeout overrides.
 *
 * The shared WebClient bean in WebClientConfig uses global defaults.
 * This factory is used when a specific endpoint needs different timeouts —
 * for example, an endpoint known to be slow but reliable.
 *
 * Typical usage in DeliveryWorker for an endpoint with custom timeout config:
 *
 *   WebClient client = webClientFactory.build(
 *       endpoint.getConnectTimeoutMs(),
 *       endpoint.getReadTimeoutMs()
 *   );
 *
 * If no custom timeouts are needed, inject the shared WebClient bean directly.
 */
@Component
public class WebClientFactory {

    /**
     * Builds a WebClient with the specified timeout values.
     *
     * @param connectTimeoutMs  maximum time to establish a TCP connection
     * @param readTimeoutMs     maximum time to wait for response bytes
     * @param writeTimeoutMs    maximum time to finish sending the request
     * @param responseTimeoutMs maximum end-to-end request/response time
     */
    public WebClient build(int connectTimeoutMs,
                           int readTimeoutMs,
                           int writeTimeoutMs,
                           int responseTimeoutMs) {

        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeoutMs)
                .responseTimeout(Duration.ofMillis(responseTimeoutMs))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(readTimeoutMs, TimeUnit.MILLISECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(writeTimeoutMs, TimeUnit.MILLISECONDS))
                );

        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    /**
     * Builds a WebClient with a single symmetric timeout applied to
     * connect, read, write, and response — convenient for simple cases.
     *
     * @param timeoutMs timeout in milliseconds for all operations
     */
    public WebClient buildWithUniformTimeout(int timeoutMs) {
        return build(timeoutMs, timeoutMs, timeoutMs, timeoutMs);
    }
}
