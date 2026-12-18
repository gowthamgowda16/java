package com.contactmanagement.service;

import com.contactmanagement.model.Contact;
import com.contactmanagement.util.JsonStorageUtil;
import com.contactmanagement.util.ValidationUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service implementation for managing personal contacts with strict user-level ownership.
 * Guarantees that users cannot view, edit, or delete contacts belonging to other users.
 */
public class ContactService implements ContactServiceInterface {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public synchronized Contact addContact(String ownerUserId, Contact contact) throws Exception {
        if (!ValidationUtil.isNotEmpty(ownerUserId)) {
            throw new SecurityException("Unauthorized: User session required to create contacts.");
        }
        if (contact == null) {
            throw new IllegalArgumentException("Contact data cannot be empty.");
        }

        // Validate required attributes
        String fullName = contact.getFullName() != null ? contact.getFullName().trim() : "";
        String phone = contact.getPhone() != null ? contact.getPhone().trim() : "";
        String email = contact.getEmail() != null ? contact.getEmail().trim().toLowerCase() : "";
        String category = contact.getCategory() != null ? contact.getCategory().trim() : "Other";
        String address = contact.getAddress() != null ? contact.getAddress().trim() : "";
        String notes = contact.getNotes() != null ? contact.getNotes().trim() : "";

        if (!ValidationUtil.isNotEmpty(fullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new IllegalArgumentException("Please provide a valid 10 to 15 digit phone number.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Please provide a valid email address.");
        }

        String contactId = "CNT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);

        Contact newContact = new Contact(
                contactId,
                ownerUserId,
                fullName,
                phone,
                email,
                address,
                category,
                notes,
                timestamp,
                timestamp
        );

        List<Contact> allContacts = JsonStorageUtil.loadContacts();
        allContacts.add(newContact);
        JsonStorageUtil.saveContacts(allContacts);

        return newContact;
    }

    @Override
    public List<Contact> getContactsByUser(String ownerUserId) {
        if (!ValidationUtil.isNotEmpty(ownerUserId)) {
            return Collections.emptyList();
        }

        List<Contact> all = JsonStorageUtil.loadContacts();
        return all.stream()
                .filter(c -> ownerUserId.equals(c.getOwnerUserId()))
                .collect(Collectors.toList());
    }

    @Override
    public Contact getContactByIdAndUser(String contactId, String ownerUserId) {
        if (!ValidationUtil.isNotEmpty(contactId) || !ValidationUtil.isNotEmpty(ownerUserId)) {
            return null;
        }

        List<Contact> all = JsonStorageUtil.loadContacts();
        for (Contact c : all) {
            if (contactId.equals(c.getContactId()) && ownerUserId.equals(c.getOwnerUserId())) {
                return c;
            }
        }
        return null;
    }

    @Override
    public synchronized boolean updateContact(String ownerUserId, Contact updated) throws Exception {
        if (!ValidationUtil.isNotEmpty(ownerUserId)) {
            throw new SecurityException("Unauthorized: Valid session required.");
        }
        if (updated == null || !ValidationUtil.isNotEmpty(updated.getContactId())) {
            throw new IllegalArgumentException("Contact ID is missing.");
        }

        String fullName = updated.getFullName() != null ? updated.getFullName().trim() : "";
        String phone = updated.getPhone() != null ? updated.getPhone().trim() : "";
        String email = updated.getEmail() != null ? updated.getEmail().trim().toLowerCase() : "";
        String category = updated.getCategory() != null ? updated.getCategory().trim() : "Other";
        String address = updated.getAddress() != null ? updated.getAddress().trim() : "";
        String notes = updated.getNotes() != null ? updated.getNotes().trim() : "";

        if (!ValidationUtil.isNotEmpty(fullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new IllegalArgumentException("Please provide a valid 10 to 15 digit phone number.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Please provide a valid email address.");
        }

        List<Contact> all = JsonStorageUtil.loadContacts();
        boolean found = false;

        for (int i = 0; i < all.size(); i++) {
            Contact existing = all.get(i);
            if (existing.getContactId().equals(updated.getContactId())) {
                // Strict ownership verification
                if (!ownerUserId.equals(existing.getOwnerUserId())) {
                    throw new SecurityException("Forbidden: You do not have permission to modify this contact.");
                }

                existing.setFullName(fullName);
                existing.setPhone(phone);
                existing.setEmail(email);
                existing.setCategory(category);
                existing.setAddress(address);
                existing.setNotes(notes);
                existing.setUpdatedAt(LocalDateTime.now().format(DATE_FORMATTER));
                found = true;
                break;
            }
        }

        if (found) {
            JsonStorageUtil.saveContacts(all);
            return true;
        } else {
            throw new NoSuchElementException("Contact not found.");
        }
    }

    @Override
    public synchronized boolean deleteContact(String contactId, String ownerUserId) throws Exception {
        if (!ValidationUtil.isNotEmpty(contactId) || !ValidationUtil.isNotEmpty(ownerUserId)) {
            throw new SecurityException("Unauthorized access attempt.");
        }

        List<Contact> all = JsonStorageUtil.loadContacts();
        Iterator<Contact> iterator = all.iterator();
        boolean deleted = false;

        while (iterator.hasNext()) {
            Contact c = iterator.next();
            if (c.getContactId().equals(contactId)) {
                // Strict ownership verification
                if (!ownerUserId.equals(c.getOwnerUserId())) {
                    throw new SecurityException("Forbidden: You cannot delete another user's contact.");
                }
                iterator.remove();
                deleted = true;
                break;
            }
        }

        if (deleted) {
            JsonStorageUtil.saveContacts(all);
            return true;
        } else {
            throw new NoSuchElementException("Contact not found with ID: " + contactId);
        }
    }

    @Override
    public List<Contact> searchContacts(String ownerUserId, String query) {
        if (!ValidationUtil.isNotEmpty(ownerUserId)) {
            return Collections.emptyList();
        }

        List<Contact> userContacts = getContactsByUser(ownerUserId);
        if (!ValidationUtil.isNotEmpty(query)) {
            return userContacts;
        }

        String lowerQuery = query.trim().toLowerCase();
        return userContacts.stream()
                .filter(c -> (c.getFullName() != null && c.getFullName().toLowerCase().contains(lowerQuery))
                        || (c.getPhone() != null && c.getPhone().toLowerCase().contains(lowerQuery))
                        || (c.getEmail() != null && c.getEmail().toLowerCase().contains(lowerQuery))
                        || (c.getCategory() != null && c.getCategory().toLowerCase().contains(lowerQuery))
                        || (c.getAddress() != null && c.getAddress().toLowerCase().contains(lowerQuery)))
                .collect(Collectors.toList());
    }

    @Override
    public int getTotalContactsCount(String ownerUserId) {
        return getContactsByUser(ownerUserId).size();
    }

    @Override
    public Map<String, Integer> getCategoryCounts(String ownerUserId) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("Family", 0);
        counts.put("Friends", 0);
        counts.put("College", 0);
        counts.put("Work", 0);
        counts.put("Other", 0);

        List<Contact> userContacts = getContactsByUser(ownerUserId);
        for (Contact c : userContacts) {
            String cat = c.getCategory() != null ? c.getCategory().trim() : "Other";
            counts.put(cat, counts.getOrDefault(cat, 0) + 1);
        }

        return counts;
    }

    @Override
    public List<Contact> getRecentContacts(String ownerUserId, int limit) {
        List<Contact> userContacts = getContactsByUser(ownerUserId);
        // Reverse so most recent additions come first
        List<Contact> reversed = new ArrayList<>(userContacts);
        Collections.reverse(reversed);

        if (reversed.size() > limit) {
            return reversed.subList(0, limit);
        }
        return reversed;
    }
}
