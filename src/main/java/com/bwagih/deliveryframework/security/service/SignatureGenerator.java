package com.bwagih.deliveryframework.security.service;

import com.bwagih.deliveryframework.security.model.SignatureInput;
import com.bwagih.deliveryframework.shared.constants.SecurityConstants;
import com.bwagih.deliveryframework.shared.exception.SignatureException;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/**
 * SignatureGenerator
 *
 * Computes the HMAC signature for an outgoing delivery request.
 *
 * Output format:
 *   sha256=<lowercase-hex-encoded-hmac>
 *
 * This format matches the GitHub webhook signature convention,
 * which most receivers already know how to verify.
 *
 * The signed message is built by SignatureInput.toSignedMessage():
 *   {eventId}.{eventType}.{timestamp}.{payload}
 *
 * Thread safety:
 *   Mac instances are NOT thread-safe. A new Mac instance is created
 *   per call — do not cache or share them across threads.
 */
@Component
public class SignatureGenerator {

    /**
     * Computes the HMAC signature for the given input.
     *
     * @param input all fields needed to compute the signature
     * @return the full signature header value, e.g. "sha256=abc123..."
     * @throws SignatureException if the JCA algorithm is unavailable or the key is invalid
     */
    public String generate(SignatureInput input) {
        try {
            String algorithmName = input.getAlgorithm().getJcaName();
            byte[] secretBytes   = input.getSecret().getBytes(StandardCharsets.UTF_8);
            byte[] messageBytes  = input.toSignedMessage().getBytes(StandardCharsets.UTF_8);

            Mac mac = Mac.getInstance(algorithmName);
            mac.init(new SecretKeySpec(secretBytes, algorithmName));
            byte[] hmacBytes = mac.doFinal(messageBytes);

            return SecurityConstants.SIGNATURE_PREFIX + HexFormat.of().formatHex(hmacBytes);

        } catch (java.security.NoSuchAlgorithmException ex) {
            throw new SignatureException(
                    "HMAC algorithm not available: " + input.getAlgorithm().getJcaName(), ex
            );
        } catch (java.security.InvalidKeyException ex) {
            throw new SignatureException(
                    "Invalid HMAC key for endpoint. Check secret configuration.", ex
            );
        }
    }
}
