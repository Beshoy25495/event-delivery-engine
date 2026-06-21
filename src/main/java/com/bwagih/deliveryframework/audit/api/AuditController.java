package com.bwagih.deliveryframework.audit.api;

import com.bwagih.deliveryframework.audit.service.AuditService;
import com.bwagih.deliveryframework.shared.constants.ApiConstants;
import com.bwagih.deliveryframework.shared.dto.response.AttemptResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.AUDIT)
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping("/{eventId}")
    public ResponseEntity<List<AttemptResponse>> getHistory(@PathVariable String eventId) {
        return ResponseEntity.ok(auditService.getHistory(eventId));
    }

    @GetMapping("/{eventId}/count")
    public ResponseEntity<Integer> getCount(@PathVariable String eventId) {
        return ResponseEntity.ok(auditService.countAttempts(eventId));
    }
}
