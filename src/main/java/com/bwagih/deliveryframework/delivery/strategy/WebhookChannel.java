package com.bwagih.deliveryframework.delivery.strategy;

import com.bwagih.deliveryframework.domain.entity.DeliveryEndpointEntity;
import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.infrastructure.properties.DeliveryProperties;
import com.bwagih.deliveryframework.security.service.SignatureService;
import com.bwagih.deliveryframework.shared.constants.HeaderConstants;
import com.bwagih.deliveryframework.shared.enums.ChannelType;
import com.bwagih.deliveryframework.shared.exception.DeliveryChannelException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebhookChannel implements DeliveryChannel {

    private final WebClient              deliveryWebClient;
    private final SignatureService       signatureService;
    private final DeliveryProperties     properties;

    @Override
    public ChannelType channelType() { return ChannelType.WEBHOOK; }

    @Override
    public void send(DeliveryEventEntity event, DeliveryEndpointEntity endpoint) {
        String timestamp = Instant.now().toString();
        try {
            var spec = deliveryWebClient.post()
                    .uri(endpoint.getTargetAddress())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HeaderConstants.EVENT_ID,       event.getId())
                    .header(HeaderConstants.EVENT_TYPE,     event.getEventType())
                    .header(HeaderConstants.TIMESTAMP,      timestamp)
                    .header(HeaderConstants.ATTEMPT_NUMBER, String.valueOf(event.getAttemptCount()))
                    .header(HeaderConstants.SOURCE,         "delivery-framework");

            if (properties.getSecurity().isEnabled() && endpoint.getSecret() != null) {
                String sig = signatureService.generate(
                        event.getId(), event.getEventType(), timestamp,
                        event.getPayload(), endpoint.getSecret(), endpoint.getSignatureAlgorithm());
                spec = spec.header(HeaderConstants.SIGNATURE, sig);
            }

            spec.bodyValue(event.getPayload())
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, resp ->
                            resp.bodyToMono(String.class).map(body ->
                                    new DeliveryChannelException(
                                            "HTTP " + resp.statusCode().value() + ": " + body,
                                            resp.statusCode().value())))
                    .toBodilessEntity()
                    .block();

        } catch (DeliveryChannelException e) {
            throw e;
        } catch (WebClientResponseException e) {
            throw new DeliveryChannelException("HTTP " + e.getStatusCode().value(), e.getStatusCode().value());
        } catch (Exception e) {
            throw new DeliveryChannelException("Network error: " + e.getMessage(), e);
        }
    }
}
