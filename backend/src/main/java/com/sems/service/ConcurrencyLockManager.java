package com.sems.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Thread-level Java Synchronization Coordinator.
 * Acquires per-resource monitor locks (synchronized blocks) OUTSIDE @Transactional service
 * boundaries so competing threads wait until the active database transaction commits.
 */
@Component
public class ConcurrencyLockManager {

    private final ConcurrentHashMap<String, Object> monitors = new ConcurrentHashMap<>();

    public <T> T runWithTierLock(Long tierId, Supplier<T> action) {
        return runWithKeyLock("tier:" + tierId, action);
    }

    public <T> T runWithVenueLock(Long venueId, Supplier<T> action) {
        if (venueId == null) {
            return action.get();
        }
        return runWithKeyLock("venue:" + venueId, action);
    }

    public <T> T runWithKeyLock(String key, Supplier<T> action) {
        Object monitor = monitors.computeIfAbsent(key, k -> new Object());
        synchronized (monitor) {
            return action.get();
        }
    }
}
