package com.civicconnect.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "email")
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "role")
    private String role = "citizen";

    @Column(name = "number")
    private String number;

    @Column(name = "location")
    private String location;

    @Column(name = "pincode")
    private String pincode;

    @Column(name = "district")
    private String district;

    @Column(name = "service_sector")
    private String serviceSector;

    @Column(name = "other_service_sector")
    private String otherServiceSector;

    @Column(name = "official_email")
    private String officialEmail;

    @Column(name = "position")
    private String position;

    @Column(name = "warnings_count")
    private int warningsCount = 0;

    @Column(name = "is_blocked")
    @JsonProperty("isBlocked")
    private boolean isBlocked = false;

    @Transient
    private String action;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    // ── Getters ────────────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getNumber() { return number; }
    public String getLocation() { return location; }
    public String getPincode() { return pincode; }
    public String getDistrict() { return district; }
    public String getServiceSector() { return serviceSector; }
    public String getOtherServiceSector() { return otherServiceSector; }
    public String getOfficialEmail() { return officialEmail; }
    public String getPosition() { return position; }
    public int getWarningsCount() { return warningsCount; }
    public boolean isBlocked() { return isBlocked; }
    public String getAction() { return action; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    // ── Setters ────────────────────────────────────────────────────────────────

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setNumber(String number) { this.number = number; }
    public void setLocation(String location) { this.location = location; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public void setDistrict(String district) { this.district = district; }
    public void setServiceSector(String serviceSector) { this.serviceSector = serviceSector; }
    public void setOtherServiceSector(String otherServiceSector) { this.otherServiceSector = otherServiceSector; }
    public void setOfficialEmail(String officialEmail) { this.officialEmail = officialEmail; }
    public void setPosition(String position) { this.position = position; }
    public void setWarningsCount(int warningsCount) { this.warningsCount = warningsCount; }
    public void setBlocked(boolean isBlocked) { this.isBlocked = isBlocked; }
    public void setAction(String action) { this.action = action; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}


