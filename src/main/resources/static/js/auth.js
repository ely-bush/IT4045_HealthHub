(() => {
    const AUTH_ENDPOINTS = {
        me: "/auth/me",
        login: "/auth/login",
        logout: "/auth/logout"
    };

    const USER_SCOPED_INPUT_IDS = [
        "appointmentUserId",
        "medicationUserId",
        "providerUserId",
        "healthUserId"
    ];

    let currentUser = null;

    function getCurrentUser() {
        return currentUser;
    }

    function setError(message) {
        const errorEl = document.getElementById("login-error");
        if (errorEl) {
            errorEl.textContent = message || "";
        }
    }

    function syncUserScopedInputs(user) {
        USER_SCOPED_INPUT_IDS.forEach((id) => {
            const input = document.getElementById(id);
            if (!input) {
                return;
            }
            if (user && user.id) {
                input.value = user.id;
                input.readOnly = true;
            } else {
                input.value = "";
                input.readOnly = false;
            }
        });
    }

    function renderAuthState(user) {
        currentUser = user || null;

        const loginForm = document.getElementById("login-form");
        const sessionInfo = document.getElementById("user-session-info");
        const userNameEl = document.getElementById("current-user-name");

        if (currentUser) {
            if (loginForm) {
                loginForm.style.display = "none";
                loginForm.reset();
            }
            if (sessionInfo) {
                sessionInfo.style.display = "";
            }
            if (userNameEl) {
                userNameEl.textContent = currentUser.name || currentUser.email || "User";
            }
            setError("");
        } else {
            if (loginForm) {
                loginForm.style.display = "";
            }
            if (sessionInfo) {
                sessionInfo.style.display = "none";
            }
            if (userNameEl) {
                userNameEl.textContent = "";
            }
        }

        syncUserScopedInputs(currentUser);
        document.dispatchEvent(new CustomEvent("auth:changed", { detail: { user: currentUser } }));
    }

    async function checkSession() {
        try {
            const response = await fetch(AUTH_ENDPOINTS.me, {
                credentials: "same-origin"
            });
            if (!response.ok) {
                renderAuthState(null);
                return null;
            }
            const user = await response.json();
            renderAuthState(user);
            return user;
        } catch (err) {
            renderAuthState(null);
            return null;
        }
    }

    async function handleLoginSubmit(event) {
        event.preventDefault();
        setError("");

        const emailInput = document.getElementById("login-email");
        const passwordInput = document.getElementById("login-password");
        const email = emailInput ? emailInput.value.trim() : "";
        const password = passwordInput ? passwordInput.value : "";

        if (!email || !password) {
            setError("Please enter both email and password.");
            return;
        }

        try {
            const response = await fetch(AUTH_ENDPOINTS.login, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                credentials: "same-origin",
                body: JSON.stringify({ email, password })
            });

            const data = await response.json().catch(() => ({}));

            if (!response.ok) {
                setError(data.error || "Invalid email or password.");
                return;
            }

            renderAuthState(data);
        } catch (err) {
            setError("Unable to reach the server. Please try again.");
        }
    }

    async function handleLogoutClick() {
        setError("");
        try {
            await fetch(AUTH_ENDPOINTS.logout, {
                method: "POST",
                credentials: "same-origin"
            });
        } finally {
            renderAuthState(null);
        }
    }

    document.addEventListener("DOMContentLoaded", () => {
        const loginForm = document.getElementById("login-form");
        const logoutBtn = document.getElementById("logout-btn");

        if (loginForm) {
            loginForm.addEventListener("submit", handleLoginSubmit);
        }
        if (logoutBtn) {
            logoutBtn.addEventListener("click", handleLogoutClick);
        }

        checkSession();
    });

    window.HealthHubAuth = {
        checkSession,
        getCurrentUser
    };

    const toggleChangePwBtn = document.getElementById("toggle-change-password-btn");
    const changePwForm = document.getElementById("change-password-form");
    const changePwMsg = document.getElementById("change-password-message");

    if (toggleChangePwBtn && changePwForm) {
        toggleChangePwBtn.addEventListener("click", () => {
            changePwForm.style.display = changePwForm.style.display === "none" ? "" : "none";
            if (changePwMsg) {
                changePwMsg.textContent = "";
            }
        });
    }

    if (changePwForm) {
        changePwForm.addEventListener("submit", async (event) => {
            event.preventDefault();
            if (!currentUser || !currentUser.id) {
                return;
            }
            const oldPassword = document.getElementById("old-password")?.value || "";
            const newPassword = document.getElementById("new-password")?.value || "";

            const response = await fetch(`/users/${currentUser.id}/change-password`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                credentials: "same-origin",
                body: JSON.stringify({ oldPassword, newPassword })
            });

            const data = await response.json().catch(() => ({}));
            if (!response.ok) {
                if (changePwMsg) {
                    changePwMsg.textContent = data.error || "Could not update password.";
                }
                return;
            }

            changePwForm.reset();
            if (changePwMsg) {
                changePwMsg.textContent = "Password updated.";
            }
        });
    }
})();