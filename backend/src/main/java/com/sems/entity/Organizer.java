package com.sems.entity;

import com.sems.entity.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ORGANIZER")
public class Organizer extends User {

    @Column(name = "organization_name", length = 150)
    private String organizationName;

    public Organizer() {}

    public Organizer(String fullName, String email, String passwordHash, String phone, String organizationName) {
        super(fullName, email, passwordHash, phone, Role.ORGANIZER);
        this.organizationName = organizationName;
    }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }
}
