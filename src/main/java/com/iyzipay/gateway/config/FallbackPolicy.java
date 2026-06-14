package com.iyzipay.gateway.config;

import java.util.ArrayList;
import java.util.List;

public class FallbackPolicy {

    public enum FallbackStrategy {
        NONE,
        RETURN_DEFAULT,
        RETURN_CACHED,
        REDIRECT_TO_BACKUP
    }

    private boolean enabled = true;
    private FallbackStrategy strategy = FallbackStrategy.NONE;
    private String defaultResponseJson;
    private long cacheTtlMs = 300000;
    private String backupEndpoint;
    private List<String> triggerErrorCodes = new ArrayList<String>();
    private List<Integer> triggerStatusCodes = new ArrayList<Integer>();

    public FallbackPolicy() {
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public FallbackStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(FallbackStrategy strategy) {
        this.strategy = strategy;
    }

    public String getDefaultResponseJson() {
        return defaultResponseJson;
    }

    public void setDefaultResponseJson(String defaultResponseJson) {
        this.defaultResponseJson = defaultResponseJson;
    }

    public long getCacheTtlMs() {
        return cacheTtlMs;
    }

    public void setCacheTtlMs(long cacheTtlMs) {
        this.cacheTtlMs = cacheTtlMs;
    }

    public String getBackupEndpoint() {
        return backupEndpoint;
    }

    public void setBackupEndpoint(String backupEndpoint) {
        this.backupEndpoint = backupEndpoint;
    }

    public List<String> getTriggerErrorCodes() {
        return triggerErrorCodes;
    }

    public void setTriggerErrorCodes(List<String> triggerErrorCodes) {
        this.triggerErrorCodes = triggerErrorCodes;
    }

    public List<Integer> getTriggerStatusCodes() {
        return triggerStatusCodes;
    }

    public void setTriggerStatusCodes(List<Integer> triggerStatusCodes) {
        this.triggerStatusCodes = triggerStatusCodes;
    }
}
