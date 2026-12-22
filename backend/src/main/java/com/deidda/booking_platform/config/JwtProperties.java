package com.deidda.booking_platform.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
    Path privateKeyPath,
    Path publicKeyPath)
{}
