package com.bwagih.deliveryframework.simulation.service;

import com.bwagih.deliveryframework.audit.service.AuditService;
import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.domain.repository.DeliveryEventRepository;
import com.bwagih.deliveryframework.outbox.service.EndpointService;
import com.bwagih.deliveryframework.outbox.service.OutboxService;
import com.bwagih.deliveryframework.retry.service.RetryService;
import com.bwagih.deliveryframework.shared.constants.ApiConstants;
import com.bwagih.deliveryframework.shared.dto.request.PublishEventRequest;
import com.bwagih.deliveryframework.shared.dto.request.RegisterEndpointRequest;
import com.bwagih.deliveryframework.shared.dto.response.DeliveryResponse;
import com.bwagih.deliveryframework.shared.enums.ChannelType;
import com.bwagih.deliveryframework.shared.enums.SignatureAlgorithm;
import com.bwagih.deliveryframework.simulation.model.SimulationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SimulationOrchestrator {

    @Value("${server.port:8081}") private String serverPort;

    private final EndpointService         endpointService;
    private final OutboxService           outboxService;
    private final AuditService            auditService;
    private final RetryService            retryService;
    private final DeliveryEventRepository eventRepository;

    public SimulationResult happyPath() throws InterruptedException {
        var endpoint = endpointService.register(buildEndpointReq("sim-happy", receiverUrl(false, 0)));
        var published = publish(endpoint.getId(), "order.created", "{\"orderId\":1001}", "sim-happy-" + System.currentTimeMillis());
        Thread.sleep(2000);
        return buildResult("happy-path", endpoint.getId(), published.getEventId(), "Delivered in one attempt.");
    }

    public SimulationResult exhaustToDlq() throws InterruptedException {
        var endpoint = endpointService.register(buildEndpointReq("sim-dlq", receiverUrl(true, 0)));
        var published = publish(endpoint.getId(), "shipment.failed", "{\"shipmentId\":3003}", "sim-dlq-" + System.currentTimeMillis());
        Thread.sleep(2000);
        for (int i = 0; i < 5; i++) { retryService.processDueRetries(); Thread.sleep(300); }
        return buildResult("exhaust-to-dlq", endpoint.getId(), published.getEventId(),
                "All retries exhausted. Event moved to DLQ. Use /replay to re-deliver.");
    }

    private RegisterEndpointRequest buildEndpointReq(String name, String url) {
        var r = new RegisterEndpointRequest();
        r.setCustomerId("sim-customer");
        r.setName(name);
        r.setChannel(ChannelType.WEBHOOK);
        r.setTargetAddress(url);
        r.setSecret("sim-secret");
        r.setSignatureAlgorithm(SignatureAlgorithm.HMAC_SHA256);
        return r;
    }

    private DeliveryResponse publish(String endpointId, String type, String payload, String key) {
        var r = new PublishEventRequest();
        r.setEndpointId(endpointId);
        r.setEventType(type);
        r.setPayload(payload);
        r.setChannel(ChannelType.WEBHOOK);
        r.setIdempotencyKey(key);
        return outboxService.publish(r);
    }

    private SimulationResult buildResult(String scenario, String endpointId, String eventId, String summary) {
        var attempts = auditService.getHistory(eventId);
        Optional<DeliveryEventEntity> event = eventRepository.findById(eventId);
        var result = new SimulationResult();
        result.setScenarioName(scenario);
        result.setEndpointId(endpointId);
        result.setEventId(eventId);
        result.setAttempts(attempts);
        result.setTotalAttempts(attempts.size());
        result.setFinalStatus(event.map(e -> e.getStatus().name()).orElse("UNKNOWN"));
        result.setSummary(summary);
        return result;
    }

    private String receiverUrl(boolean fail, long delay) {
        return "http://localhost:" + serverPort + ApiConstants.SIMULATE_RECEIVE
                + "?fail=" + fail + "&delay=" + delay;
    }
}
