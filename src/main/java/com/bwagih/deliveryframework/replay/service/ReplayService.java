package com.bwagih.deliveryframework.replay.service;

import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.domain.entity.ReplayTaskEntity;
import com.bwagih.deliveryframework.domain.repository.DeadLetterEventRepository;
import com.bwagih.deliveryframework.domain.repository.DeliveryEventRepository;
import com.bwagih.deliveryframework.domain.repository.ReplayTaskRepository;
import com.bwagih.deliveryframework.shared.dto.request.ReplayRequest;
import com.bwagih.deliveryframework.shared.dto.response.ReplayResponse;
import com.bwagih.deliveryframework.shared.dto.response.ReplayResult;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import com.bwagih.deliveryframework.shared.enums.RetryStatus;
import com.bwagih.deliveryframework.shared.utility.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReplayService {

    private final DeliveryEventRepository    eventRepository;
    private final DeadLetterEventRepository  dlqRepository;
    private final ReplayTaskRepository       replayTaskRepository;

    @Transactional
    public ReplayResponse replay(ReplayRequest request) {
        Instant now = Instant.now();
        List<ReplayResult> results = new ArrayList<>();

        for (String eventId : request.getEventIds()) {
            results.add(processOne(eventId, request.getReason(), now));
        }

        long accepted = results.stream().filter(ReplayResult::isAccepted).count();
        return ReplayResponse.builder()
                .requested(results.size())
                .accepted((int) accepted)
                .rejected((int)(results.size() - accepted))
                .results(results)
                .build();
    }

    private ReplayResult processOne(String eventId, String reason, Instant now) {
        Optional<DeliveryEventEntity> eventOpt = eventRepository.findById(eventId);
        if (eventOpt.isEmpty())
            return ReplayResult.builder().eventId(eventId).accepted(false).reason("Event not found").build();

        DeliveryEventEntity event = eventOpt.get();
        if (event.getStatus() != DeliveryStatus.DEAD)
            return ReplayResult.builder().eventId(eventId).accepted(false)
                    .reason("Status is " + event.getStatus() + ", expected DEAD").build();

        if (dlqRepository.findByOriginalEvent_Id(eventId).isEmpty())
            return ReplayResult.builder().eventId(eventId).accepted(false).reason("No DLQ entry found").build();

        event.setStatus(DeliveryStatus.PENDING);
        event.setRetryStatus(RetryStatus.NONE);
        event.setNextRetryAt(null);
        event.setUpdatedAt(now);
        eventRepository.save(event);

        dlqRepository.markReplayed(eventId, now);

        ReplayTaskEntity task = new ReplayTaskEntity();
        task.setId(IdGenerator.prefixed("rpl"));
        task.setEventId(eventId);
        task.setReason(reason);
        task.setRequestedAt(now);
        task.setExecutedAt(now);
        replayTaskRepository.save(task);

        log.info("Replay: accepted eventId={}", eventId);
        return ReplayResult.builder().eventId(eventId).accepted(true).replayedAt(now).build();
    }
}
