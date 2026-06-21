package com.bwagih.deliveryframework.security.service;

import com.bwagih.deliveryframework.shared.constants.SecurityConstants;
import com.bwagih.deliveryframework.shared.enums.SignatureAlgorithm;
import com.bwagih.deliveryframework.shared.exception.SignatureException;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Service
public class SignatureService {

    public String generate(String eventId, String eventType, String timestamp,
                           String payload, String secret, SignatureAlgorithm algorithm) {
        try {
            String message = eventId + "." + eventType + "." + timestamp + "." + payload;
            String jcaName = algorithm.getJcaName();
            byte[] secretBytes  = secret.getBytes(StandardCharsets.UTF_8);
            byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);
            Mac mac = Mac.getInstance(jcaName);
            mac.init(new SecretKeySpec(secretBytes, jcaName));
            return SecurityConstants.SIGNATURE_PREFIX + HexFormat.of().formatHex(mac.doFinal(messageBytes));
        } catch (Exception ex) {
            throw new SignatureException("HMAC generation failed: " + ex.getMessage(), ex);
        }
    }

    public boolean verify(String eventId, String eventType, String timestamp,
                          String payload, String secret, SignatureAlgorithm algorithm,
                          String receivedSignature) {
        if (receivedSignature == null || !receivedSignature.startsWith(SecurityConstants.SIGNATURE_PREFIX)) {
            throw new SignatureException("Invalid signature format");
        }
        String expected = generate(eventId, eventType, timestamp, payload, secret, algorithm);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                receivedSignature.getBytes(StandardCharsets.UTF_8));
    }
}
