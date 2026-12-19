package com.szewczus.portfolio.health;

import com.szewczus.portfolio.api.HealthApi;
import com.szewczus.portfolio.api.model.HealthResponse;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@RestController
public class HealthController implements HealthApi {

    @Override
    public HealthResponse getHealth() {
        return new HealthResponse("UP", OffsetDateTime.now(ZoneOffset.UTC));
    }
}
