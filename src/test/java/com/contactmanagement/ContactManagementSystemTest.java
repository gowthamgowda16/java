package com.contactmanagement;

import com.contactmanagement.model.Contact;
import com.contactmanagement.model.User;
import com.contactmanagement.service.ContactService;
import com.contactmanagement.service.UserService;
import com.contactmanagement.util.JsonStorageUtil;
import com.contactmanagement.util.ValidationUtil;
import org.junit.jupiter.api.*;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive automated test suite verifying core business logic, validation rules,
 * password hashing, JSON persistence, and user contact ownership isolation.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ContactManagementSystemTest {

    private static UserService userService;
    private static ContactService contactService;

    private static String testUserAUsername;
    private static String testUserAEmail;
    private static String testUserAPassword;
    private static User testUserA;

    private static String testUserBUsername;
    private static String testUserBEmail;
    private static String testUserBPassword;
    private static User testUserB;

    private static String sharedTestContactId;

    @BeforeAll
    static void setUpAll() {
        userService = new UserService();
        contactService = new ContactService();

        // Ensure JSON storage is initialized
        JsonStorageUtil.initializeStorage();

        String suffix = UUID.randomUUID().toString().substring(0, 6);
        testUserAUsername = "test_user_a_" + suffix;
        testUserAEmail = "usera_" + suffix + "@example.com";
        testUserAPassword = "SecurePassword123";

        testUserBUsername = "test_user_b_" + suffix;
        testUserBEmail = "userb_" + suffix + "@example.com";
        testUserBPassword = "AnotherPassword456";
    }

    @Test
    @Order(1)
    @DisplayName("ValidationUtil: Format checks and XSS escaping")
    void testValidationUtilities() {
        // Email validation
        assertTrue(ValidationUtil.isValidEmail("john.doe@example.com"));
        assertTrue(ValidationUtil.isValidEmail("student123@college.edu"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));
        assertFalse(ValidationUtil.isValidEmail("@missingusername.com"));

        // Username validation
        assertTrue(ValidationUtil.isValidUsername("john_doe12"));
        assertFalse(ValidationUtil.isValidUsername("ab")); // Too short
        assertFalse(ValidationUtil.isValidUsername("user name with spaces"));
        assertFalse(ValidationUtil.isValidUsername("user@with$special#"));

        // Phone validation
        assertTrue(ValidationUtil.isValidPhone("+91 9876543210"));
        assertTrue(ValidationUtil.isValidPhone("9876543210"));
        assertTrue(ValidationUtil.isValidPhone("123-456-7890"));
        assertFalse(ValidationUtil.isValidPhone("12345")); // Too short
        assertFalse(ValidationUtil.isValidPhone("not-a-number-at-all"));

        // XSS defense escaping
        String maliciousHtml = "<script>alert('XSS')</script> & \"quote\"";
        String escaped = ValidationUtil.escapeHtml(maliciousHtml);
        assertFalse(escaped.contains("<script>"));
        assertTrue(escaped.contains("&lt;script&gt;"));
        assertTrue(escaped.contains("&amp;"));
        assertTrue(escaped.contains("&quot;"));
    }

    @Test
    @Order(2)
    @DisplayName("BCrypt: Password hashing and verification")
    void testPasswordHashing() {
        String rawPassword = "MySecretPassword!";
        String hash = ValidationUtil.hashPassword(rawPassword);

        assertNotNull(hash);
        assertNotEquals(rawPassword, hash);
        assertTrue(hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$"));

        // Correct password matches
        assertTrue(ValidationUtil.checkPassword(rawPassword, hash));
        // Wrong password fails
        assertFalse(ValidationUtil.checkPassword("WrongPassword", hash));
    }

    @Test
    @Order(3)
    @DisplayName("UserService: Register User A and User B")
    void testUserRegistration() throws Exception {
        testUserA = userService.register(testUserAUsername, testUserAEmail, testUserAPassword, "User Alpha");
        assertNotNull(testUserA);
        assertNotNull(testUserA.getUserId());
        assertEquals(testUserAUsername, testUserA.getUsername());
        assertEquals(testUserAEmail, testUserA.getEmail());

        testUserB = userService.register(testUserBUsername, testUserBEmail, testUserBPassword, "User Beta");
        assertNotNull(testUserB);
        assertNotNull(testUserB.getUserId());
    }

    @Test
    @Order(4)
    @DisplayName("UserService: Prevent duplicate username and email")
    void testDuplicateUserPrevention() {
        // Duplicate username
        assertThrows(IllegalStateException.class, () -> {
            userService.register(testUserAUsername, "different_email@example.com", "Password123", "Duplicate User");
        });

        // Duplicate email
        assertThrows(IllegalStateException.class, () -> {
            userService.register("unique_user_999", testUserAEmail, "Password123", "Duplicate Email");
        });
    }

    @Test
    @Order(5)
    @DisplayName("UserService: User login authentication")
    void testUserLogin() throws Exception {
        // Login with username
        User loggedInUser = userService.login(testUserAUsername, testUserAPassword);
        assertNotNull(loggedInUser);
        assertEquals(testUserA.getUserId(), loggedInUser.getUserId());

        // Login with email
        User loggedInByEmail = userService.login(testUserAEmail, testUserAPassword);
        assertNotNull(loggedInByEmail);
        assertEquals(testUserA.getUserId(), loggedInByEmail.getUserId());

        // Invalid password
        assertThrows(IllegalArgumentException.class, () -> {
            userService.login(testUserAUsername, "IncorrectPassword");
        });

        // Non-existent user
        assertThrows(IllegalArgumentException.class, () -> {
            userService.login("non_existent_user_xyz", "SomePassword");
        });
    }

    @Test
    @Order(6)
    @DisplayName("ContactService: Add contacts for User A")
    void testAddContacts() throws Exception {
        Contact contact1 = new Contact();
        contact1.setFullName("Ramesh Sharma");
        contact1.setPhone("+91 9811122233");
        contact1.setEmail("ramesh@college.edu");
        contact1.setCategory("College");
        contact1.setAddress("Bangalore, India");
        contact1.setNotes("Lab partner for Web Tech project");

        Contact savedContact = contactService.addContact(testUserA.getUserId(), contact1);
        assertNotNull(savedContact);
        assertNotNull(savedContact.getContactId());
        assertEquals(testUserA.getUserId(), savedContact.getOwnerUserId());
        sharedTestContactId = savedContact.getContactId();

        // Add a second contact for User A
        Contact contact2 = new Contact();
        contact2.setFullName("Priya Patel");
        contact2.setPhone("9822233344");
        contact2.setEmail("priya@family.org");
        contact2.setCategory("Family");
        contact2.setAddress("Mumbai, India");
        contactService.addContact(testUserA.getUserId(), contact2);

        assertEquals(2, contactService.getTotalContactsCount(testUserA.getUserId()));
    }

    @Test
    @Order(7)
    @DisplayName("ContactService: Strict User Isolation and Ownership Checks")
    void testUserContactIsolation() {
        // User B has 0 contacts initially
        List<Contact> userBContacts = contactService.getContactsByUser(testUserB.getUserId());
        assertEquals(0, userBContacts.size());

        // User B cannot fetch User A's contact by ID
        Contact forbiddenContact = contactService.getContactByIdAndUser(sharedTestContactId, testUserB.getUserId());
        assertNull(forbiddenContact, "User B should not be able to retrieve User A's contact.");

        // User B cannot edit User A's contact
        Contact forgedContact = new Contact();
        forgedContact.setContactId(sharedTestContactId);
        forgedContact.setFullName("Hacked Name");
        forgedContact.setPhone("9999999999");
        forgedContact.setEmail("hacker@bad.com");

        assertThrows(SecurityException.class, () -> {
            contactService.updateContact(testUserB.getUserId(), forgedContact);
        });

        // User B cannot delete User A's contact
        assertThrows(SecurityException.class, () -> {
            contactService.deleteContact(sharedTestContactId, testUserB.getUserId());
        });
    }

    @Test
    @Order(8)
    @DisplayName("ContactService: Update Contact by authorized Owner")
    void testUpdateContact() throws Exception {
        Contact toUpdate = contactService.getContactByIdAndUser(sharedTestContactId, testUserA.getUserId());
        assertNotNull(toUpdate);

        toUpdate.setFullName("Ramesh Sharma (Updated)");
        toUpdate.setNotes("Updated lab notes");
        toUpdate.setCategory("Friends");

        boolean result = contactService.updateContact(testUserA.getUserId(), toUpdate);
        assertTrue(result);

        Contact fetched = contactService.getContactByIdAndUser(sharedTestContactId, testUserA.getUserId());
        assertEquals("Ramesh Sharma (Updated)", fetched.getFullName());
        assertEquals("Friends", fetched.getCategory());
        assertEquals("Updated lab notes", fetched.getNotes());
    }

    @Test
    @Order(9)
    @DisplayName("ContactService: Search Contacts by Name, Phone, and Email")
    void testSearchContacts() {
        // Search by name substring
        List<Contact> nameResults = contactService.searchContacts(testUserA.getUserId(), "Ramesh");
        assertEquals(1, nameResults.size());

        // Search by phone substring
        List<Contact> phoneResults = contactService.searchContacts(testUserA.getUserId(), "98222");
        assertEquals(1, phoneResults.size());
        assertEquals("Priya Patel", phoneResults.get(0).getFullName());

        // Search by category
        List<Contact> catResults = contactService.searchContacts(testUserA.getUserId(), "Family");
        assertEquals(1, catResults.size());

        // Search with non-matching term
        List<Contact> emptyResults = contactService.searchContacts(testUserA.getUserId(), "NonExistentKeywordXYZ");
        assertEquals(0, emptyResults.size());
    }

    @Test
    @Order(10)
    @DisplayName("ContactService: Category counts and metrics")
    void testCategoryMetrics() {
        Map<String, Integer> counts = contactService.getCategoryCounts(testUserA.getUserId());
        assertNotNull(counts);
        assertTrue(counts.containsKey("Family"));
        assertTrue(counts.containsKey("Friends"));
        assertEquals(1, counts.get("Family"));
        assertEquals(1, counts.get("Friends"));
    }

    @Test
    @Order(11)
    @DisplayName("ContactService: Delete Contact by authorized Owner")
    void testDeleteContact() throws Exception {
        boolean deleted = contactService.deleteContact(sharedTestContactId, testUserA.getUserId());
        assertTrue(deleted);

        // Verify contact is gone
        Contact afterDelete = contactService.getContactByIdAndUser(sharedTestContactId, testUserA.getUserId());
        assertNull(afterDelete);

        assertEquals(1, contactService.getTotalContactsCount(testUserA.getUserId()));
    }

    @Test
    @Order(12)
    @DisplayName("JsonStorage: data/ folder exists inside the project root and contains JSON files")
    void testJsonStorageLocation() {
        String dirPath = JsonStorageUtil.getDataDirectoryPath();
        assertNotNull(dirPath);

        File dir = new File(dirPath);
        assertTrue(dir.exists(), "data/ directory must exist at: " + dirPath);
        assertTrue(dir.isDirectory(), "data/ must be a directory");

        // Confirm it lives inside the project root (user.dir/data) or the configured override
        String expectedBase = System.getProperty("cms.data.dir",
                System.getProperty("user.dir") + File.separator + "data");
        assertEquals(new File(expectedBase).getAbsolutePath(), dir.getAbsolutePath(),
                "data directory must be inside the project folder (visible in VS Code)");

        File usersFile    = new File(dir, "users.json");
        File contactsFile = new File(dir, "contacts.json");
        assertTrue(usersFile.exists(),    "users.json must exist in data/");
        assertTrue(contactsFile.exists(), "contacts.json must exist in data/");
    }
}
