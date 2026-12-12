package com.sems.entity;

import com.sems.entity.enums.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {

    public Admin() {}

    public Admin(String fullName, String email, String passwordHash, String phone) {
        super(fullName, email, passwordHash, phone, Role.ADMIN);
    }
}
