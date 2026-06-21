package com.bwagih.deliveryframework.shared.dto.response;

import lombok.Builder;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
public class ReplayResponse implements Serializable {
    private int requested;
    private int accepted;
    private int rejected;
    private List<ReplayResult> results;
}
