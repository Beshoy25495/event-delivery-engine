package com.bwagih.deliveryframework.security.service;

import com.bwagih.deliveryframework.security.model.SignatureInput;
import com.bwagih.deliveryframework.shared.constants.SecurityConstants;
import com.bwagih.deliveryframework.shared.exception.SignatureException;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * SignatureVerifier
 *
 * Verifies that an inbound signature header matches the expected HMAC.
 *
 * Used by receivers who want to verify that a webhook they received
 * genuinely came from this framework and was not tampered with.
 *
 * Timing-safe comparison:
 *   MessageDigest.isEqual() performs a constant-time comparison.
 *   A naive string equals() would allow timing attacks where an attacker
 *   measures response time to infer correct characters one by one.
 *   Constant-time comparison removes that signal.
 */
@Component
public class SignatureVerifier {

    private final SignatureGenerator generator;

    public SignatureVerifier(SignatureGenerator generator) {
        this.generator = generator;
    }

    /**
     * Returns true if the provided signature matches the expected HMAC.
     *
     * @param input             all fields used to recompute the expected signature
     * @param receivedSignature the value from the X-Delivery-Signature header
     * @return true if the signature is valid
     * @throws SignatureException if the received signature format is invalid
     */
    public boolean verify(SignatureInput input, String receivedSignature) {
        if (receivedSignature == null || receivedSignature.isBlank()) {
            throw new SignatureException("Received signature is null or empty");
        }

        if (!receivedSignature.startsWith(SecurityConstants.SIGNATURE_PREFIX)) {
            throw new SignatureException(
                    "Received signature must start with '" + SecurityConstants.SIGNATURE_PREFIX + "'"
            );
        }

        String expectedSignature = generator.generate(input);

        // Constant-time comparison — prevents timing attacks
        byte[] expectedBytes = expectedSignature.getBytes(StandardCharsets.UTF_8);
        byte[] receivedBytes  = receivedSignature.getBytes(StandardCharsets.UTF_8);

        return MessageDigest.isEqual(expectedBytes, receivedBytes);
    }
}
