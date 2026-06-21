package com.bwagih.deliveryframework.audit.service;

import com.bwagih.deliveryframework.audit.mapper.AuditMapper;
import com.bwagih.deliveryframework.domain.entity.DeliveryAttemptEntity;
import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.domain.repository.DeliveryAttemptRepository;
import com.bwagih.deliveryframework.shared.dto.response.AttemptResponse;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import com.bwagih.deliveryframework.shared.utility.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final DeliveryAttemptRepository attemptRepository;
    private final AuditMapper auditMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordAttempt(DeliveryEventEntity event, String endpointId,
                               int attemptNumber, DeliveryStatus status,
                               Integer httpStatus, String errorMessage, Long durationMs) {
        DeliveryAttemptEntity attempt = new DeliveryAttemptEntity();
        attempt.setId(IdGenerator.prefixed("att"));
        attempt.setEvent(event);
        attempt.setEndpointId(endpointId);
        attempt.setAttemptNumber(attemptNumber);
        attempt.setStatus(status);
        attempt.setHttpStatus(httpStatus);
        attempt.setErrorMessage(errorMessage != null && errorMessage.length() > 2000
                ? errorMessage.substring(0, 2000) : errorMessage);
        attempt.setDurationMs(durationMs);
        attemptRepository.save(attempt);
        log.info("Audit: event={} attempt={} status={}", event.getId(), attemptNumber, status);
    }

    @Transactional(readOnly = true)
    public List<AttemptResponse> getHistory(String eventId) {
        return auditMapper.toResponseList(
                attemptRepository.findByEvent_IdOrderByAttemptNumberAsc(eventId));
    }

    @Transactional(readOnly = true)
    public int countAttempts(String eventId) {
        return attemptRepository.countByEvent_Id(eventId);
    }
}
