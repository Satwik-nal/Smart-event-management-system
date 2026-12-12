package com.sems.entity;

import com.sems.entity.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ATTENDEE")
public class Attendee extends User {

    @Column(name = "interests_json", columnDefinition = "JSON")
    private String interestsJson;

    public Attendee() {}

    public Attendee(String fullName, String email, String passwordHash, String phone, String interestsJson) {
        super(fullName, email, passwordHash, phone, Role.ATTENDEE);
        this.interestsJson = interestsJson;
    }

    public String getInterestsJson() { return interestsJson; }
    public void setInterestsJson(String interestsJson) { this.interestsJson = interestsJson; }
}
