package com.frauddetection.system.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.risk")
public class RiskProperties {

    private double highAmountThreshold;
    private double foreignLocationScore;
    private double highAmountScore;
    private double riskyDeviceScore;
    private int velocityThreshold;
    private double velocityScore;
    private double locationChangeScore;

    public double getHighAmountThreshold() {
        return highAmountThreshold;
    }

    public void setHighAmountThreshold(double highAmountThreshold) {
        this.highAmountThreshold = highAmountThreshold;
    }

    public double getForeignLocationScore() {
        return foreignLocationScore;
    }

    public void setForeignLocationScore(double foreignLocationScore) {
        this.foreignLocationScore = foreignLocationScore;
    }

    public double getHighAmountScore() {
        return highAmountScore;
    }

    public void setHighAmountScore(double highAmountScore) {
        this.highAmountScore = highAmountScore;
    }

    public double getRiskyDeviceScore() {
        return riskyDeviceScore;
    }

    public void setRiskyDeviceScore(double riskyDeviceScore) {
        this.riskyDeviceScore = riskyDeviceScore;
    }

    public int getVelocityThreshold() {
        return velocityThreshold;
    }

    public void setVelocityThreshold(int velocityThreshold) {
        this.velocityThreshold = velocityThreshold;
    }

    public double getVelocityScore() {
        return velocityScore;
    }

    public void setVelocityScore(double velocityScore) {
        this.velocityScore = velocityScore;
    }

    public double getLocationChangeScore() {
        return locationChangeScore;
    }

    public void setLocationChangeScore(double locationChangeScore) {
        this.locationChangeScore = locationChangeScore;
    }
}
