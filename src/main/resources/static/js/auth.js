(() => {
    const AUTH_ENDPOINTS = {
        me: "/auth/me",
        login: "/auth/login",
        logout: "/auth/logout"
    };

    let currentUser = null;
    let sessionPromise = null;

    function getCurrentUser() {
        return currentUser;
    }

    function loginDestination() {
        const requested = new URLSearchParams(location.search).get("next");
        const allowedPages = [
            "home.html",
            "care-team.html",
            "appointments.html",
            "medications.html",
            "problems.html",
            "profile.html"
        ];
        return allowedPages.includes(requested) ? requested : "home.html";
    }

    function setError(message) {
        const errorEl = document.getElementById("login-error");
        if (errorEl) {
            errorEl.textContent = message || "";
        }
    }

    function renderAuthState(user) {
        currentUser = user || null;
        const userLink = document.getElementById("currentUserLink");
        if (userLink && currentUser) {
            userLink.textContent = currentUser.name || currentUser.email || "User";
        }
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
        } catch (error) {
            renderAuthState(null);
            return null;
        }
    }

    function requireAuth() {
        if (!sessionPromise) {
            sessionPromise = checkSession();
        }
        return sessionPromise.then((user) => {
            if (!user) {
                const next = `${location.pathname.split("/").pop()}${location.search}`;
                location.replace(`login.html?next=${encodeURIComponent(next)}`);
            }
            return user;
        });
    }

    async function resolveUserIdByEmail(email) {
        const normalizedEmail = email.trim().toLowerCase();
        if (!normalizedEmail) {
            return null;
        }

        const response = await fetch("/users", {
            credentials: "same-origin"
        });
        if (!response.ok) {
            throw new Error(`Unable to look up user email: status ${response.status}`);
        }

        const users = await response.json();
        if (!Array.isArray(users)) {
            throw new Error("User lookup returned an invalid response.");
        }
        const matchedUser = users.find((user) =>
            typeof user.email === "string" && user.email.trim().toLowerCase() === normalizedEmail
        );
        return matchedUser ? matchedUser.id : null;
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
            location.replace(loginDestination());
        } catch (err) {
            setError("Unable to reach the server. Please try again.");
        }
    }

    async function handleLogoutClick() {
        setError("");
        try {
            const response = await fetch(AUTH_ENDPOINTS.logout, {
                method: "POST",
                credentials: "same-origin"
            });
            if (!response.ok) {
                throw new Error(`Logout failed with status ${response.status}`);
            }
            renderAuthState(null);
            location.replace("login.html");
        } catch (error) {
            console.error(error);
            window.alert("Unable to log out. Please try again.");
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

        sessionPromise = checkSession();
        if (loginForm) {
            sessionPromise.then((user) => {
                if (user) {
                    location.replace(loginDestination());
                }
            });
        } else {
            sessionPromise.then((user) => {
                if (!user) {
                    const next = `${location.pathname.split("/").pop()}${location.search}`;
                    location.replace(`login.html?next=${encodeURIComponent(next)}`);
                }
            });
        }
    });

    window.HealthHubAuth = {
        checkSession,
        getCurrentUser,
        requireAuth,
        resolveUserIdByEmail
    };

    document.addEventListener("DOMContentLoaded", () => {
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
                const oldPassword = document.getElementById("old-password").value;
                const newPassword = document.getElementById("new-password").value;

                try {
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
                } catch (error) {
                    console.error(error);
                    if (changePwMsg) {
                        changePwMsg.textContent = "Unable to reach the server. Please try again.";
                    }
                }
            });
        }
    });
})();