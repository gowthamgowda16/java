package com.contactmanagement.service;

import com.contactmanagement.model.Contact;
import java.util.List;
import java.util.Map;

/**
 * Service interface defining contact lifecycle management, search, and statistics.
 * Every operation strictly enforces user ownership.
 */
public interface ContactServiceInterface {

    /**
     * Adds a new contact bound to the owner's userId.
     *
     * @param ownerUserId User ID of the logged-in owner
     * @param contact     Contact details to add
     * @return Saved Contact with generated ID and timestamps
     * @throws Exception If validation fails or storage error occurs
     */
    Contact addContact(String ownerUserId, Contact contact) throws Exception;

    /**
     * Retrieves all contacts belonging to the specified owner.
     *
     * @param ownerUserId User ID of the owner
     * @return List of contacts belonging strictly to this user
     */
    List<Contact> getContactsByUser(String ownerUserId);

    /**
     * Retrieves a specific contact by its ID, enforcing owner verification.
     *
     * @param contactId   Unique contact ID
     * @param ownerUserId User ID of the requesting user
     * @return Contact entity, or null if not found or unauthorized
     */
    Contact getContactByIdAndUser(String contactId, String ownerUserId);

    /**
     * Updates an existing contact, verifying that the requesting user is the owner.
     *
     * @param ownerUserId User ID of the requesting user
     * @param contact     Contact with updated fields
     * @return true if updated successfully, false otherwise
     * @throws Exception If input is invalid or contact does not belong to owner
     */
    boolean updateContact(String ownerUserId, Contact contact) throws Exception;

    /**
     * Deletes a contact, strictly verifying owner authorization.
     *
     * @param contactId   ID of contact to delete
     * @param ownerUserId User ID of requesting user
     * @return true if deleted, false otherwise
     * @throws Exception If contact not found or access denied
     */
    boolean deleteContact(String contactId, String ownerUserId) throws Exception;

    /**
     * Searches contacts belonging to the owner by name, phone, or email.
     *
     * @param ownerUserId User ID of the owner
     * @param query       Search keyword
     * @return Matching contacts list
     */
    List<Contact> searchContacts(String ownerUserId, String query);

    /**
     * Returns the total count of contacts owned by the user.
     *
     * @param ownerUserId User ID of the owner
     * @return Total count
     */
    int getTotalContactsCount(String ownerUserId);

    /**
     * Returns a map containing counts per category (Family, Friends, College, Work, Other).
     *
     * @param ownerUserId User ID of the owner
     * @return Map of category names to counts
     */
    Map<String, Integer> getCategoryCounts(String ownerUserId);

    /**
     * Retrieves the most recently added or updated contacts for dashboard preview.
     *
     * @param ownerUserId User ID of the owner
     * @param limit       Maximum number of recent contacts to return
     * @return List of recent contacts
     */
    List<Contact> getRecentContacts(String ownerUserId, int limit);
}
