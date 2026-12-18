package com.contactmanagement.model;

import java.io.Serializable;

/**
 * Model class representing an individual contact belonging to a registered user.
 * Each contact is bound to its owner's userId to guarantee data isolation and security.
 */
public class Contact implements Serializable {
    private static final long serialVersionUID = 1L;

    private String contactId;
    private String ownerUserId;
    private String fullName;
    private String phone;
    private String email;
    private String address;
    private String category; // e.g., Family, Friends, College, Work, Other
    private String notes;
    private String createdAt;
    private String updatedAt;

    /**
     * Default no-argument constructor required for Gson serialization/deserialization.
     */
    public Contact() {
    }

    /**
     * Parameterized constructor for Contact.
     *
     * @param contactId   Unique ID for this contact
     * @param ownerUserId User ID of the owner who created this contact
     * @param fullName    Full name of the contact
     * @param phone       Phone number of the contact
     * @param email       Email address of the contact
     * @param address     Physical address or location
     * @param category    Category label (Family, Friends, College, Work, Other)
     * @param notes       Optional notes or remarks
     * @param createdAt   Timestamp of creation
     * @param updatedAt   Timestamp of latest update
     */
    public Contact(String contactId, String ownerUserId, String fullName, String phone,
                   String email, String address, String category, String notes,
                   String createdAt, String updatedAt) {
        this.contactId = contactId;
        this.ownerUserId = ownerUserId;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.category = category;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters

    public String getContactId() {
        return contactId;
    }

    public void setContactId(String contactId) {
        this.contactId = contactId;
    }

    public String getOwnerUserId() {
        return ownerUserId;
    }

    public void setOwnerUserId(String ownerUserId) {
        this.ownerUserId = ownerUserId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Contact{" +
                "contactId='" + contactId + '\'' +
                ", ownerUserId='" + ownerUserId + '\'' +
                ", fullName='" + fullName + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", category='" + category + '\'' +
                '}';
    }
}
