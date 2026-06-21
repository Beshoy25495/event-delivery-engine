package com.bwagih.deliveryframework.infrastructure.dispatcher;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PartitionResolver {

    @Value("${delivery.dispatcher.partition-count:1}") private int partitionCount;
    @Value("${delivery.dispatcher.this-partition:0}")  private int thisPartition;

    public int resolvePartition(String endpointId) {
        return (endpointId.hashCode() & 0x7FFFFFFF) % partitionCount;
    }

    public boolean isOwnedByThisNode(String endpointId) {
        return resolvePartition(endpointId) == thisPartition;
    }
}
