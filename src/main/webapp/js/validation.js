/**
 * CONTACT MANAGEMENT SYSTEM - CLIENT-SIDE VALIDATION & INTERACTIVITY
 * Validates inputs before submission, handles delete confirmation modals,
 * and extracts URL query parameters for user notifications.
 */

// Regular expressions for validation
const EMAIL_REGEX = /^[a-zA-Z0-9_+&*-]+(?:\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\.)+[a-zA-Z]{2,7}$/;
const USERNAME_REGEX = /^[a-zA-Z0-9_]{3,20}$/;
const PHONE_REGEX = /^\+?[0-9\s\-]{10,18}$/;

/**
 * Validates the User Registration Form.
 */
function validateRegisterForm() {
    clearErrors();
    let isValid = true;

    const fullName = document.getElementById("fullName");
    const username = document.getElementById("username");
    const email = document.getElementById("email");
    const password = document.getElementById("password");
    const confirmPassword = document.getElementById("confirmPassword");

    if (!fullName || !fullName.value.trim()) {
        showError("fullName", "Full name is required.");
        isValid = false;
    }

    if (!username || !username.value.trim()) {
        showError("username", "Username is required.");
        isValid = false;
    } else if (!USERNAME_REGEX.test(username.value.trim())) {
        showError("username", "Username must be 3-20 characters long (letters, numbers, underscores only).");
        isValid = false;
    }

    if (!email || !email.value.trim()) {
        showError("email", "Email address is required.");
        isValid = false;
    } else if (!EMAIL_REGEX.test(email.value.trim())) {
        showError("email", "Please enter a valid email address.");
        isValid = false;
    }

    if (!password || !password.value) {
        showError("password", "Password is required.");
        isValid = false;
    } else if (password.value.length < 6) {
        showError("password", "Password must be at least 6 characters long.");
        isValid = false;
    }

    if (!confirmPassword || !confirmPassword.value) {
        showError("confirmPassword", "Please confirm your password.");
        isValid = false;
    } else if (password && password.value !== confirmPassword.value) {
        showError("confirmPassword", "Passwords do not match.");
        isValid = false;
    }

    return isValid;
}

/**
 * Validates the User Login Form.
 */
function validateLoginForm() {
    clearErrors();
    let isValid = true;

    const usernameOrEmail = document.getElementById("usernameOrEmail");
    const password = document.getElementById("password");

    if (!usernameOrEmail || !usernameOrEmail.value.trim()) {
        showError("usernameOrEmail", "Please enter your username or email.");
        isValid = false;
    }

    if (!password || !password.value) {
        showError("password", "Please enter your password.");
        isValid = false;
    }

    return isValid;
}

/**
 * Validates the Add/Edit Contact Form.
 */
function validateContactForm() {
    clearErrors();
    let isValid = true;

    const fullName = document.getElementById("fullName");
    const phone = document.getElementById("phone");
    const email = document.getElementById("email");
    const category = document.getElementById("category");

    if (!fullName || !fullName.value.trim()) {
        showError("fullName", "Contact full name is required.");
        isValid = false;
    }

    if (!phone || !phone.value.trim()) {
        showError("phone", "Phone number is required.");
        isValid = false;
    } else {
        const trimmedPhone = phone.value.trim();
        const digitsOnly = trimmedPhone.replace(/\D/g, "");
        if (!PHONE_REGEX.test(trimmedPhone) || digitsOnly.length < 10 || digitsOnly.length > 15) {
            showError("phone", "Please enter a valid phone number (10 to 15 digits).");
            isValid = false;
        }
    }

    if (!email || !email.value.trim()) {
        showError("email", "Email address is required.");
        isValid = false;
    } else if (!EMAIL_REGEX.test(email.value.trim())) {
        showError("email", "Please enter a valid email address.");
        isValid = false;
    }

    if (!category || !category.value) {
        showError("category", "Please select a category.");
        isValid = false;
    }

    return isValid;
}

/**
 * Displays error text below an input field and adds error styling.
 */
function showError(fieldId, message) {
    const field = document.getElementById(fieldId);
    if (field) {
        field.classList.add("error");
    }
    const errorSpan = document.getElementById(fieldId + "Error");
    if (errorSpan) {
        errorSpan.textContent = message;
        errorSpan.style.display = "block";
    }
}

/**
 * Clears all inline error styles and messages.
 */
function clearErrors() {
    const errorInputs = document.querySelectorAll(".form-control.error");
    errorInputs.forEach(el => el.classList.remove("error"));

    const errorSpans = document.querySelectorAll(".field-error");
    errorSpans.forEach(el => {
        el.textContent = "";
        el.style.display = "none";
    });
}

/**
 * Open confirmation modal before deleting a contact.
 */
function openDeleteModal(contactId, contactName) {
    const modal = document.getElementById("deleteModal");
    const deleteIdInput = document.getElementById("modalDeleteId");
    const deleteTargetName = document.getElementById("modalTargetName");

    if (modal && deleteIdInput && deleteTargetName) {
        deleteIdInput.value = contactId;
        deleteTargetName.textContent = contactName;
        modal.classList.add("show");
    }
}

/**
 * Closes the confirmation modal.
 */
function closeDeleteModal() {
    const modal = document.getElementById("deleteModal");
    if (modal) {
        modal.classList.remove("show");
    }
}

/**
 * Automatically parses URL query parameters (e.g. ?error=... or ?success=...)
 * to render notifications on static HTML pages like login.html and register.html.
 */
document.addEventListener("DOMContentLoaded", function () {
    const urlParams = new URLSearchParams(window.location.search);
    const alertContainer = document.getElementById("urlAlertContainer");

    if (alertContainer) {
        const error = urlParams.get("error");
        const success = urlParams.get("success");
        const message = urlParams.get("message");

        if (error) {
            alertContainer.innerHTML = '<div class="alert alert-danger">' + escapeHtml(error) + '</div>';
        } else if (success) {
            alertContainer.innerHTML = '<div class="alert alert-success">' + escapeHtml(success) + '</div>';
        } else if (message) {
            alertContainer.innerHTML = '<div class="alert alert-success">' + escapeHtml(message) + '</div>';
        }
    }
});

/**
 * Simple client-side HTML escaping helper.
 */
function escapeHtml(text) {
    if (!text) return "";
    return text
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}
