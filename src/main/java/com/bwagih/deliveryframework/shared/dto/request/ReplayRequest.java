package com.bwagih.deliveryframework.shared.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
public class ReplayRequest implements Serializable {
    @NotEmpty private List<String> eventIds;
    private String reason;
}
