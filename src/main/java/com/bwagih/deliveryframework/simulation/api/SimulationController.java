package com.bwagih.deliveryframework.simulation.api;

import com.bwagih.deliveryframework.domain.repository.DeliveryEventRepository;
import com.bwagih.deliveryframework.shared.constants.ApiConstants;
import com.bwagih.deliveryframework.shared.constants.HeaderConstants;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import com.bwagih.deliveryframework.simulation.model.ReceivedWebhook;
import com.bwagih.deliveryframework.simulation.model.SimulationResult;
import com.bwagih.deliveryframework.simulation.model.SimulationStatus;
import com.bwagih.deliveryframework.simulation.service.SimulationOrchestrator;
import com.bwagih.deliveryframework.simulation.service.SimulationReceiverService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping(ApiConstants.SIMULATE)
@RequiredArgsConstructor
public class SimulationController {

    private final SimulationOrchestrator     orchestrator;
    private final SimulationReceiverService  receiverService;
    private final DeliveryEventRepository    eventRepository;

    @PostMapping("/receive")
    public ResponseEntity<Map<String, String>> receive(
            @RequestBody(required = false) String payload,
            @RequestHeader(value = HeaderConstants.EVENT_ID,       required = false) String eventId,
            @RequestHeader(value = HeaderConstants.EVENT_TYPE,     required = false) String eventType,
            @RequestHeader(value = HeaderConstants.SIGNATURE,      required = false) String signature,
            @RequestHeader(value = HeaderConstants.ATTEMPT_NUMBER, required = false) String attempt,
            @RequestHeader(value = HeaderConstants.TIMESTAMP,      required = false) String timestamp,
            @RequestParam(defaultValue = "false") boolean fail,
            @RequestParam(defaultValue = "0")     long    delay) {

        if (delay > 0) try { Thread.sleep(Math.min(delay, 30_000)); } catch (InterruptedException ignored) {}

        if (fail) {
            log.warn("SimReceiver: 503 for eventId={}", eventId);
            return ResponseEntity.status(503).body(Map.of("status", "error", "message", "Simulated failure"));
        }

        receiverService.record(eventId, eventType, signature, attempt, timestamp, payload);
        log.info("SimReceiver: accepted eventId={} attempt={}", eventId, attempt);
        return ResponseEntity.ok(Map.of("status", "accepted", "eventId", eventId != null ? eventId : "unknown"));
    }

    @GetMapping("/received")
    public ResponseEntity<List<ReceivedWebhook>> getReceived() {
        return ResponseEntity.ok(receiverService.getAll());
    }

    @DeleteMapping("/received")
    public ResponseEntity<Void> clearReceived() {
        receiverService.clear();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/happy-path")
    public ResponseEntity<SimulationResult> happyPath() throws InterruptedException {
        return ResponseEntity.ok(orchestrator.happyPath());
    }

    @PostMapping("/exhaust-to-dlq")
    public ResponseEntity<SimulationResult> exhaustToDlq() throws InterruptedException {
        return ResponseEntity.ok(orchestrator.exhaustToDlq());
    }

    @GetMapping("/status")
    public ResponseEntity<SimulationStatus> status() {
        var s = new SimulationStatus();
        s.setPending(eventRepository.countByStatus(DeliveryStatus.PENDING));
        s.setInProgress(eventRepository.countByStatus(DeliveryStatus.IN_PROGRESS));
        s.setSuccess(eventRepository.countByStatus(DeliveryStatus.SUCCESS));
        s.setFailed(eventRepository.countByStatus(DeliveryStatus.FAILED));
        s.setDead(eventRepository.countByStatus(DeliveryStatus.DEAD));
        s.setCheckedAt(Instant.now().toString());
        return ResponseEntity.ok(s);
    }
}
