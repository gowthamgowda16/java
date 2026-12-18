package com.contactmanagement.util;

import com.contactmanagement.model.Contact;
import com.contactmanagement.model.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Utility class managing thread-safe JSON file persistence for Users and Contacts.
 *
 * DATA STORAGE LOCATION:
 * -----------------------------------------------------------------------
 * By default, JSON files are stored in the "data/" folder inside the
 * project root (same directory as pom.xml and src/).
 * This makes both users.json and contacts.json visible and editable
 * directly inside VS Code's Explorer panel.
 *
 * Project structure:
 *   ContactManagementSystem/
 *     data/
 *       users.json        <-- visible in VS Code
 *       contacts.json     <-- visible in VS Code
 *     src/
 *     pom.xml
 *
 * When deploying to Apache Tomcat 11, set the system property
 * -Dcms.data.dir=<absolute path to your project data folder>
 * in Tomcat's setenv.bat / setenv.sh so Tomcat writes to the same folder.
 *
 * Example setenv.bat line:
 *   set "CATALINA_OPTS=-Dcms.data.dir=D:\ContactManagementSystem\ContactManagementSystem\data"
 * -----------------------------------------------------------------------
 */
public class JsonStorageUtil {

    /**
     * Resolves the data directory path with the following priority:
     *  1. System property "cms.data.dir"  → set this in Tomcat's setenv.bat for deployment
     *  2. user.dir + "/data"              → works automatically for Maven tests and VS Code dev
     *
     * During "mvn test" or "mvn package", user.dir is the project root,
     * so data/ inside the project root is used automatically.
     */
    private static final String DATA_DIR_PATH = resolveDataDir();

    private static String resolveDataDir() {
        // Check for explicit system property (used in Tomcat deployment)
        String explicitDir = System.getProperty("cms.data.dir");
        if (explicitDir != null && !explicitDir.trim().isEmpty()) {
            return explicitDir.trim();
        }
        // Default: data/ folder inside the project root (user.dir during Maven execution)
        return System.getProperty("user.dir") + File.separator + "data";
    }

    private static final File DATA_DIR  = new File(DATA_DIR_PATH);
    private static final File USERS_FILE    = new File(DATA_DIR, "users.json");
    private static final File CONTACTS_FILE = new File(DATA_DIR, "contacts.json");

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private static final ReentrantReadWriteLock userLock    = new ReentrantReadWriteLock();
    private static final ReentrantReadWriteLock contactLock = new ReentrantReadWriteLock();

    private static final Type USER_LIST_TYPE    = new TypeToken<ArrayList<User>>()    {}.getType();
    private static final Type CONTACT_LIST_TYPE = new TypeToken<ArrayList<Contact>>() {}.getType();

    static {
        initializeStorage();
    }

    private JsonStorageUtil() {
        // Static utility — no instantiation
    }

    /**
     * Creates the data/ directory and JSON files if they do not already exist.
     * Called once when the class is first loaded.
     */
    public static synchronized void initializeStorage() {
        try {
            if (!DATA_DIR.exists()) {
                boolean created = DATA_DIR.mkdirs();
                if (created) {
                    System.out.println("[STORAGE] Created data directory at: " + DATA_DIR.getAbsolutePath());
                }
            }

            if (!USERS_FILE.exists()) {
                writeInitialJsonArray(USERS_FILE);
                System.out.println("[STORAGE] Initialized " + USERS_FILE.getAbsolutePath());
            }

            if (!CONTACTS_FILE.exists()) {
                writeInitialJsonArray(CONTACTS_FILE);
                System.out.println("[STORAGE] Initialized " + CONTACTS_FILE.getAbsolutePath());
            }

            System.out.println("[STORAGE] Data directory: " + DATA_DIR.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("[STORAGE ERROR] Failed to initialize JSON storage: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void writeInitialJsonArray(File file) throws IOException {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            writer.write("[]");
            writer.flush();
        }
    }

    /**
     * Returns the absolute path of the data directory (for display/logging purposes only).
     * Never expose this to end users in the browser.
     */
    public static String getDataDirectoryPath() {
        return DATA_DIR.getAbsolutePath();
    }

    // =========================================================================
    // USER PERSISTENCE
    // =========================================================================

    /**
     * Loads all users from users.json in a thread-safe manner.
     * Returns an empty list if the file is missing, empty, or unreadable.
     */
    public static List<User> loadUsers() {
        userLock.readLock().lock();
        try {
            if (!USERS_FILE.exists() || USERS_FILE.length() == 0) {
                return new ArrayList<>();
            }
            try (Reader reader = new InputStreamReader(new FileInputStream(USERS_FILE), StandardCharsets.UTF_8)) {
                List<User> list = gson.fromJson(reader, USER_LIST_TYPE);
                return list != null ? list : new ArrayList<>();
            } catch (Exception e) {
                System.err.println("[STORAGE ERROR] Reading users.json failed: " + e.getMessage());
                return new ArrayList<>();
            }
        } finally {
            userLock.readLock().unlock();
        }
    }

    /**
     * Saves all users to users.json.
     * Uses an atomic temp-file write + rename to prevent file corruption.
     */
    public static void saveUsers(List<User> users) throws IOException {
        userLock.writeLock().lock();
        try {
            File tempFile = new File(DATA_DIR, "users.json.tmp");
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(tempFile), StandardCharsets.UTF_8)) {
                gson.toJson(users != null ? users : new ArrayList<>(), USER_LIST_TYPE, writer);
                writer.flush();
            }
            Files.move(tempFile.toPath(), USERS_FILE.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            userLock.writeLock().unlock();
        }
    }

    // =========================================================================
    // CONTACT PERSISTENCE
    // =========================================================================

    /**
     * Loads all contacts from contacts.json in a thread-safe manner.
     * Returns an empty list if the file is missing, empty, or unreadable.
     */
    public static List<Contact> loadContacts() {
        contactLock.readLock().lock();
        try {
            if (!CONTACTS_FILE.exists() || CONTACTS_FILE.length() == 0) {
                return new ArrayList<>();
            }
            try (Reader reader = new InputStreamReader(new FileInputStream(CONTACTS_FILE), StandardCharsets.UTF_8)) {
                List<Contact> list = gson.fromJson(reader, CONTACT_LIST_TYPE);
                return list != null ? list : new ArrayList<>();
            } catch (Exception e) {
                System.err.println("[STORAGE ERROR] Reading contacts.json failed: " + e.getMessage());
                return new ArrayList<>();
            }
        } finally {
            contactLock.readLock().unlock();
        }
    }

    /**
     * Saves all contacts to contacts.json.
     * Uses an atomic temp-file write + rename to prevent file corruption.
     */
    public static void saveContacts(List<Contact> contacts) throws IOException {
        contactLock.writeLock().lock();
        try {
            File tempFile = new File(DATA_DIR, "contacts.json.tmp");
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(tempFile), StandardCharsets.UTF_8)) {
                gson.toJson(contacts != null ? contacts : new ArrayList<>(), CONTACT_LIST_TYPE, writer);
                writer.flush();
            }
            Files.move(tempFile.toPath(), CONTACTS_FILE.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            contactLock.writeLock().unlock();
        }
    }
}
