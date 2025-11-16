package com.wesleybritovlk.backofficeprocessmanager.app.process;

public interface ProcessEnum {
    public enum Status {
        OPEN,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED,
        EXPIRED
    }

    public enum Urgency {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }
}
