package com.bwagih.deliveryframework.infrastructure.webclient;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
public class WebClientConfig {

    @Value("${delivery.http.connect-timeout-ms:5000}")  private int connectTimeoutMs;
    @Value("${delivery.http.read-timeout-ms:10000}")    private int readTimeoutMs;
    @Value("${delivery.http.write-timeout-ms:10000}")   private int writeTimeoutMs;
    @Value("${delivery.http.response-timeout-ms:15000}") private int responseTimeoutMs;

    @Bean
    public WebClient deliveryWebClient() {
        return build(connectTimeoutMs, readTimeoutMs, writeTimeoutMs, responseTimeoutMs);
    }

    public WebClient build(int connectMs, int readMs, int writeMs, int responseMs) {
        HttpClient http = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectMs)
                .responseTimeout(Duration.ofMillis(responseMs))
                .doOnConnected(c -> c
                        .addHandlerLast(new ReadTimeoutHandler(readMs, TimeUnit.MILLISECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(writeMs, TimeUnit.MILLISECONDS)));
        return WebClient.builder().clientConnector(new ReactorClientHttpConnector(http)).build();
    }
}
