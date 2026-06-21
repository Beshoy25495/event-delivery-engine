package com.bwagih.deliveryframework.security.service;

import com.bwagih.deliveryframework.domain.entity.DeliveryEndpointEntity;
import com.bwagih.deliveryframework.domain.repository.DeliveryEndpointRepository;
import com.bwagih.deliveryframework.shared.exception.EndpointNotFoundException;
import com.bwagih.deliveryframework.shared.exception.SignatureException;
import org.springframework.stereotype.Component;

/**
 * SecretResolver
 *
 * Loads the HMAC signing secret for a given endpoint.
 *
 * The secret is stored in DELIVERY_ENDPOINT.SECRET.
 * In production it should be encrypted at rest using a KMS key —
 * the decryption would happen here before returning the plaintext secret.
 *
 * This class is the single place where the secret is accessed.
 * If encryption is added later, only this class changes.
 */
@Component
public class SecretResolver {

    private final DeliveryEndpointRepository endpointRepository;

    public SecretResolver(DeliveryEndpointRepository endpointRepository) {
        this.endpointRepository = endpointRepository;
    }

    /**
     * Returns the plaintext HMAC secret for the given endpoint.
     *
     * @param endpointId the endpoint whose secret to load
     * @return the signing secret
     * @throws EndpointNotFoundException if the endpoint does not exist
     * @throws SignatureException        if the endpoint has no secret configured
     */
    public String resolve(String endpointId) {
        DeliveryEndpointEntity entity = endpointRepository.findById(endpointId)
                .orElseThrow(() -> new EndpointNotFoundException(endpointId));

        if (entity.getSecret() == null || entity.getSecret().isBlank()) {
            throw new SignatureException(
                    "Endpoint has no HMAC secret configured: " + endpointId
            );
        }

        // TODO: decrypt entity.getSecret() here if encryption-at-rest is enabled.
        return entity.getSecret();
    }
}
