package com.bwagih.deliveryframework.shared.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SignatureAlgorithm {
    HMAC_SHA256("HmacSHA256"),
    HMAC_SHA512("HmacSHA512");
    private final String jcaName;
}
