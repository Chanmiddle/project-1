(function () {
    const TOKEN_KEY = "navcomAuthToken";
    const USER_KEY = "navcomAuthUser";
    const LEGACY_TOKEN_KEYS = ["authToken", "token"];

    function escapeHtml(value) {
        return String(value ?? "")
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#039;");
    }

    function findAuthToken() {
        return [TOKEN_KEY].concat(LEGACY_TOKEN_KEYS).reduce(function (token, key) {
            return token || localStorage.getItem(key) || sessionStorage.getItem(key);
        }, "");
    }

    function clearAuthState() {
        [TOKEN_KEY, USER_KEY].concat(LEGACY_TOKEN_KEYS).forEach(function (key) {
            localStorage.removeItem(key);
            sessionStorage.removeItem(key);
        });
    }

    function storedUser() {
        const raw = localStorage.getItem(USER_KEY) || sessionStorage.getItem(USER_KEY);
        if (!raw) {
            return null;
        }
        try {
            return JSON.parse(raw);
        } catch (error) {
            return null;
        }
    }

    function applyClientRole(user) {
        const role = String(user?.userType || "").toLowerCase();
        if (role === "admin" || role === "enduser") {
            document.body.dataset.role = role;
        }
    }

    function renderLoginWall() {
        if (document.getElementById("auth-login-wall")) {
            return;
        }

        document.body.classList.remove("auth-pending");
        document.body.classList.add("auth-locked");
        const wall = document.createElement("section");
        wall.id = "auth-login-wall";
        wall.className = "auth-wall";
        wall.setAttribute("aria-modal", "true");
        wall.setAttribute("role", "dialog");
        wall.setAttribute("aria-labelledby", "auth-wall-title");
        wall.innerHTML = "" +
            "<div class=\"auth-wall-art\" aria-hidden=\"true\"></div>" +
            "<form id=\"auth-wall-form\" class=\"auth-wall-card\">" +
            "<button class=\"auth-wall-close\" type=\"button\" aria-label=\"Close login\">&times;</button>" +
            "<p class=\"auth-wall-kicker\">Protected Workspace</p>" +
            "<h2 id=\"auth-wall-title\">Login</h2>" +
            "<p id=\"auth-wall-error\" class=\"auth-wall-error\" hidden></p>" +
            "<label class=\"auth-wall-field\">" +
            "<svg viewBox=\"0 0 24 24\" fill=\"none\" aria-hidden=\"true\"><path d=\"M4.75 6.75h14.5v10.5H4.75z\" stroke=\"currentColor\" stroke-width=\"1.7\"/><path d=\"m5.25 7.25 6.75 5 6.75-5\" stroke=\"currentColor\" stroke-width=\"1.7\" stroke-linecap=\"round\" stroke-linejoin=\"round\"/></svg>" +
            "<input id=\"auth-wall-email\" type=\"email\" autocomplete=\"email\" placeholder=\"Email\" required>" +
            "</label>" +
            "<label class=\"auth-wall-field\">" +
            "<svg viewBox=\"0 0 24 24\" fill=\"none\" aria-hidden=\"true\"><path d=\"M7.75 10.25V8a4.25 4.25 0 0 1 8.5 0v2.25\" stroke=\"currentColor\" stroke-width=\"1.7\" stroke-linecap=\"round\"/><path d=\"M6.25 10.25h11.5v8H6.25z\" stroke=\"currentColor\" stroke-width=\"1.7\"/><path d=\"M12 13.35v1.8\" stroke=\"currentColor\" stroke-width=\"1.7\" stroke-linecap=\"round\"/></svg>" +
            "<input id=\"auth-wall-password\" type=\"password\" autocomplete=\"current-password\" placeholder=\"Password\" required>" +
            "</label>" +
            "<div class=\"auth-wall-row\"><label><input id=\"auth-wall-remember\" type=\"checkbox\" checked>Remember me</label><button id=\"auth-wall-forgot\" type=\"button\">Forgot Password?</button></div>" +
            "<button id=\"auth-wall-submit\" class=\"auth-wall-submit\" type=\"submit\">Login</button>" +
            "<p class=\"auth-wall-register\">Don't have an account? <a href=\"/register/user\">Register</a></p>" +
            "</form>";
        document.body.appendChild(wall);

        wall.querySelector(".auth-wall-close").addEventListener("click", function () {
            window.location.assign("/login");
        });
        wall.querySelector("#auth-wall-forgot").addEventListener("click", function () {
            showWallError("Password reset is not enabled yet. Contact an administrator to reset your account.");
        });
        wall.querySelector("#auth-wall-form").addEventListener("submit", submitWallLogin);
        wall.querySelector("#auth-wall-email").focus();
    }

    function showWallError(message) {
        const error = document.getElementById("auth-wall-error");
        if (!error) {
            return;
        }
        error.textContent = message;
        error.hidden = false;
    }

    async function submitWallLogin(event) {
        event.preventDefault();
        const form = event.currentTarget;
        const submit = document.getElementById("auth-wall-submit");
        const remember = document.getElementById("auth-wall-remember").checked;
        const storage = remember ? localStorage : sessionStorage;
        const payload = {
            email: document.getElementById("auth-wall-email").value.trim(),
            password: document.getElementById("auth-wall-password").value
        };

        submit.disabled = true;
        submit.textContent = "Signing in...";

        try {
            const response = await fetch("/api/auth/login", {
                method: "POST",
                credentials: "same-origin",
                headers: {"Content-Type": "application/json", "Accept": "application/json"},
                body: JSON.stringify(payload)
            });

            if (!response.ok) {
                clearAuthState();
                showWallError("Invalid email or password.");
                return;
            }

            const result = await response.json();
            clearAuthState();
            storage.setItem(TOKEN_KEY, result.token);
            storage.setItem(USER_KEY, JSON.stringify(result.user || {}));
            window.location.assign(result.redirectUrl || window.location.pathname);
        } catch (error) {
            showWallError("Unable to reach the login service. Try again.");
        } finally {
            submit.disabled = false;
            submit.textContent = "Login";
        }
    }

    function setText(id, value) {
        const element = document.getElementById(id);
        if (element) {
            element.textContent = value;
        }
    }

    function roleGuard() {
        const role = String(document.body.dataset.role || "").toLowerCase();
        const isAdmin = role === "admin";
        document.querySelectorAll("[data-admin-only]").forEach(function (element) {
            if (!isAdmin) {
                element.remove();
            }
        });
        document.querySelectorAll("[data-enduser-only]").forEach(function (element) {
            if (isAdmin) {
                element.remove();
            }
        });
    }

    async function loadDashboardProfile() {
        const token = findAuthToken();
        const headers = {"Accept": "application/json"};
        if (token) {
            headers.Authorization = "Bearer " + token;
        }
        const response = await fetch("/api/dashboard/me", {
            credentials: "same-origin",
            headers: headers
        });

        if (response.status === 401) {
            clearAuthState();
            renderLoginWall();
            return;
        }

        if (!response.ok) {
            renderLoginWall();
            return;
        }

        const dashboard = await response.json();
        if (dashboard.profile) {
            applyClientRole(dashboard.profile);
            roleGuard();
            setText("dashboard-profile-name", dashboard.profile.firstName + " " + dashboard.profile.lastName);
        }
        document.body.classList.remove("auth-pending");
        if (dashboard.metrics) {
            setText("metric-request-websites", dashboard.metrics.requestWebSites ?? 0);
            setText("metric-request-media", dashboard.metrics.requestMedia ?? 0);
            setText("metric-devices", dashboard.metrics.devices ?? 0);
            setText("metric-device-alerts", dashboard.metrics.deviceAlerts ?? 0);
        }
        renderLatestWebsites(dashboard.latestWebSites || []);
    }

    function renderLatestWebsites(rows) {
        const body = document.getElementById("latest-websites-body");
        if (!body) {
            return;
        }

        if (rows.length === 0) {
            body.innerHTML = "<tr><td colspan=\"4\">No personal activity has been captured yet.</td></tr>";
            return;
        }

        body.innerHTML = rows.map(function (row) {
            return "<tr>" +
                "<td>" + escapeHtml(row.rowNumber) + "</td>" +
                "<td><strong>" + escapeHtml(row.website) + "</strong></td>" +
                "<td><span class=\"chip blue\">" + escapeHtml(row.status) + "</span></td>" +
                "<td>" + escapeHtml(row.user) + "</td>" +
                "</tr>";
        }).join("");
    }

    document.addEventListener("DOMContentLoaded", function () {
        const token = findAuthToken();
        if (token) {
            const user = storedUser();
            applyClientRole(user);
            if (user) {
                roleGuard();
            }
        }
        loadDashboardProfile().catch(function (error) {
            console.error(error);
            renderLoginWall();
        });
    });
})();
