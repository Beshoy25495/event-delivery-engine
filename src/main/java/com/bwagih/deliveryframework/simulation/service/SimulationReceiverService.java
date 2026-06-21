package com.bwagih.deliveryframework.simulation.service;

import com.bwagih.deliveryframework.simulation.model.ReceivedWebhook;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class SimulationReceiverService {

    private final CopyOnWriteArrayList<ReceivedWebhook> log = new CopyOnWriteArrayList<>();

    public void record(String eventId, String eventType, String signature,
                       String attempt, String timestamp, String payload) {
        ReceivedWebhook r = new ReceivedWebhook();
        r.setEventId(eventId);
        r.setEventType(eventType);
        r.setSignature(signature);
        r.setAttemptNumber(attempt);
        r.setTimestamp(timestamp);
        r.setPayload(payload != null ? payload : "");
        r.setReceivedAt(Instant.now().toString());
        this.log.add(r);
    }

    public List<ReceivedWebhook> getAll() {
        return Collections.unmodifiableList(this.log);
    }

    public void clear() { this.log.clear(); }
}
