package com.bwagih.deliveryframework.replay.api;

import com.bwagih.deliveryframework.replay.service.ReplayService;
import com.bwagih.deliveryframework.shared.constants.ApiConstants;
import com.bwagih.deliveryframework.shared.dto.request.ReplayRequest;
import com.bwagih.deliveryframework.shared.dto.response.ReplayResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiConstants.REPLAY)
@RequiredArgsConstructor
public class ReplayController {

    private final ReplayService replayService;

    @PostMapping
    public ResponseEntity<ReplayResponse> replay(@Valid @RequestBody ReplayRequest request) {
        return ResponseEntity.ok(replayService.replay(request));
    }
}
