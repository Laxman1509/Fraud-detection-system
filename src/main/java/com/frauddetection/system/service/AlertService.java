package com.frauddetection.system.service;

import com.frauddetection.system.dto.FraudDecision;
import org.springframework.stereotype.Service;

@Service
public class AlertService {

    public boolean shouldRaiseAlert(FraudDecision decision) {
        return decision == FraudDecision.STEP_UP || decision == FraudDecision.BLOCK;
    }
}
