package com.sems.strategy;

/**
 * OOP Abstraction:
 * NotificationService interface with Email and SMS implementations.
 */
public interface NotificationService {
    String getChannel();
    void send(String recipient, String subject, String message);
}
