package com.bwagih.deliveryframework.outbox.api;

import com.bwagih.deliveryframework.outbox.service.OutboxService;
import com.bwagih.deliveryframework.shared.constants.ApiConstants;
import com.bwagih.deliveryframework.shared.dto.request.PublishEventRequest;
import com.bwagih.deliveryframework.shared.dto.response.DeliveryResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiConstants.PUBLISH)
@RequiredArgsConstructor
public class OutboxController {

    private final OutboxService outboxService;

    @PostMapping
    public ResponseEntity<DeliveryResponse> publish(@Valid @RequestBody PublishEventRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(outboxService.publish(request));
    }
}
