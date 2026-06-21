package com.bwagih.deliveryframework.outbox.api;

import com.bwagih.deliveryframework.outbox.service.EndpointService;
import com.bwagih.deliveryframework.shared.constants.ApiConstants;
import com.bwagih.deliveryframework.shared.dto.request.RegisterEndpointRequest;
import com.bwagih.deliveryframework.shared.dto.response.EndpointResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.ENDPOINTS)
@RequiredArgsConstructor
public class EndpointController {

    private final EndpointService endpointService;

    @PostMapping
    public ResponseEntity<EndpointResponse> register(@Valid @RequestBody RegisterEndpointRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(endpointService.register(request));
    }

    @GetMapping
    public ResponseEntity<List<EndpointResponse>> list(@RequestParam(required = false) String customerId) {
        return ResponseEntity.ok(customerId != null
                ? endpointService.findByCustomer(customerId)
                : endpointService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EndpointResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(endpointService.findById(id));
    }

    @PutMapping("/{id}/disable")
    public ResponseEntity<EndpointResponse> disable(@PathVariable String id) {
        return ResponseEntity.ok(endpointService.disable(id));
    }

    @PutMapping("/{id}/enable")
    public ResponseEntity<EndpointResponse> enable(@PathVariable String id) {
        return ResponseEntity.ok(endpointService.enable(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        endpointService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
