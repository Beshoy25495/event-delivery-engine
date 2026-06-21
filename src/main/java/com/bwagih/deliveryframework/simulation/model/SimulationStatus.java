package com.bwagih.deliveryframework.simulation.model;

import lombok.Data;
import java.io.Serializable;

@Data
public class SimulationStatus implements Serializable {
    private long   pending;
    private long   inProgress;
    private long   success;
    private long   failed;
    private long   dead;
    private String checkedAt;
}
