package com.bwagih.deliveryframework.dlq.api;

import com.bwagih.deliveryframework.dlq.service.DeadLetterService;
import com.bwagih.deliveryframework.domain.entity.DeadLetterEventEntity;
import com.bwagih.deliveryframework.shared.constants.ApiConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.DLQ)
@RequiredArgsConstructor
public class DlqController {

    private final DeadLetterService deadLetterService;

    @GetMapping
    public ResponseEntity<List<DeadLetterEventEntity>> getAll(
            @RequestParam(required = false) String endpointId) {
        return ResponseEntity.ok(endpointId != null
                ? deadLetterService.findByEndpoint(endpointId)
                : deadLetterService.findAll());
    }

    @GetMapping("/unreplayed")
    public ResponseEntity<List<DeadLetterEventEntity>> getUnreplayed() {
        return ResponseEntity.ok(deadLetterService.findUnreplayed());
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<DeadLetterEventEntity> getByEventId(@PathVariable String eventId) {
        return deadLetterService.findByOriginalEventId(eventId)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
