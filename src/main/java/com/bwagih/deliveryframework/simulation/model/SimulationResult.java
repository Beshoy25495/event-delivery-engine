package com.bwagih.deliveryframework.simulation.model;

import com.bwagih.deliveryframework.shared.dto.response.AttemptResponse;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
public class SimulationResult implements Serializable {
    private String  scenarioName;
    private String  endpointId;
    private String  eventId;
    private String  finalStatus;
    private int     totalAttempts;
    private String  summary;
    private List<AttemptResponse> attempts;
}
