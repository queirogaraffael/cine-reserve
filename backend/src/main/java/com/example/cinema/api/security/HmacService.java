package com.example.cinema.api.security;

import com.example.cinema.api.util.HmacUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class HmacService {

    private final String secret;

    public HmacService(@Value("${security.hash.secret}") String secret) {
        this.secret = secret;
    }

    public String hmacSha256(String value) {
        return HmacUtils.compute(value, secret);
    }
}
