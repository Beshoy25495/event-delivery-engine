package com.bwagih.deliveryframework.outbox.service;

import com.bwagih.deliveryframework.domain.entity.DeliveryEndpointEntity;
import com.bwagih.deliveryframework.domain.repository.DeliveryEndpointRepository;
import com.bwagih.deliveryframework.outbox.mapper.OutboxMapper;
import com.bwagih.deliveryframework.shared.dto.request.RegisterEndpointRequest;
import com.bwagih.deliveryframework.shared.dto.response.EndpointResponse;
import com.bwagih.deliveryframework.shared.exception.EndpointNotFoundException;
import com.bwagih.deliveryframework.shared.utility.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EndpointService {

    private final DeliveryEndpointRepository endpointRepository;
    private final OutboxMapper outboxMapper;

    @Transactional
    public EndpointResponse register(RegisterEndpointRequest request) {
        DeliveryEndpointEntity entity = new DeliveryEndpointEntity();
        entity.setId(IdGenerator.prefixed("ep"));
        entity.setCustomerId(request.getCustomerId());
        entity.setName(request.getName());
        entity.setChannel(request.getChannel());
        entity.setTargetAddress(request.getTargetAddress());
        entity.setSecret(request.getSecret());
        entity.setSignatureAlgorithm(request.getSignatureAlgorithm());
        entity.setEnabled(true);
        return outboxMapper.toEndpointResponse(endpointRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public EndpointResponse findById(String id) {
        return outboxMapper.toEndpointResponse(loadOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<EndpointResponse> findAll() {
        return outboxMapper.toEndpointResponseList(endpointRepository.findAll());
    }

    @Transactional(readOnly = true)
    public List<EndpointResponse> findByCustomer(String customerId) {
        return outboxMapper.toEndpointResponseList(endpointRepository.findByCustomerId(customerId));
    }

    @Transactional
    public EndpointResponse disable(String id) {
        DeliveryEndpointEntity e = loadOrThrow(id);
        e.setEnabled(false);
        return outboxMapper.toEndpointResponse(endpointRepository.save(e));
    }

    @Transactional
    public EndpointResponse enable(String id) {
        DeliveryEndpointEntity e = loadOrThrow(id);
        e.setEnabled(true);
        return outboxMapper.toEndpointResponse(endpointRepository.save(e));
    }

    @Transactional
    public void delete(String id) {
        endpointRepository.delete(loadOrThrow(id));
    }

    public DeliveryEndpointEntity loadOrThrow(String id) {
        return endpointRepository.findById(id)
                .orElseThrow(() -> new EndpointNotFoundException(id));
    }
}
