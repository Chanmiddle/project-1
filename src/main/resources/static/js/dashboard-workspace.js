(function () {
    const TOKEN_KEY = "navcomAuthToken";
    const LEGACY_TOKEN_KEYS = ["authToken", "token"];

    function token() {
        return [TOKEN_KEY].concat(LEGACY_TOKEN_KEYS).reduce(function (found, key) {
            return found || localStorage.getItem(key) || sessionStorage.getItem(key);
        }, "");
    }

    async function api(path) {
        const headers = {"Accept": "application/json"};
        const authToken = token();
        if (authToken) {
            headers.Authorization = "Bearer " + authToken;
        }
        const response = await fetch(path, {credentials: "same-origin", headers: headers});
        if (response.status === 401) {
            window.location.assign("/login");
            return null;
        }
        if (!response.ok) {
            throw new Error("Request failed: " + path);
        }
        return response.json();
    }

    function escapeHtml(value) {
        return String(value ?? "")
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#039;");
    }

    function statusClass(status) {
        const normalized = String(status || "").toLowerCase();
        if (normalized.includes("online") || normalized.includes("resolved")) {
            return "green";
        }
        if (normalized.includes("warning") || normalized.includes("progress") || normalized.includes("urgent") || normalized.includes("high")) {
            return "amber";
        }
        if (normalized.includes("offline") || normalized.includes("closed")) {
            return "gray";
        }
        return "blue";
    }

    function dateLabel(value) {
        if (!value) {
            return "Not recorded";
        }
        const date = new Date(value);
        return Number.isNaN(date.getTime()) ? String(value) : date.toLocaleString();
    }

    async function renderRooms() {
        const target = document.getElementById("rooms-grid");
        if (!target) {
            return;
        }
        const payload = await api("/api/rooms");
        const rooms = payload?.rooms || [];
        if (rooms.length === 0) {
            target.innerHTML = "<div class=\"empty-canvas\">No room assets are registered yet.</div>";
            return;
        }
        target.innerHTML = rooms.map(function (room) {
            const assets = Array.isArray(room.assets) ? room.assets : [];
            return "<article class=\"room-card\">" +
                "<div class=\"room-card-head\"><div><p>Physical Space</p><h3>" + escapeHtml(room.roomName) + "</h3></div><span>" + escapeHtml(room.totalAssets) + " assets</span></div>" +
                "<div class=\"room-stats\">" +
                "<span><strong>" + escapeHtml(room.online) + "</strong>Online</span>" +
                "<span><strong>" + escapeHtml(room.warning) + "</strong>Warning</span>" +
                "<span><strong>" + escapeHtml(room.offline) + "</strong>Offline</span>" +
                "</div>" +
                "<div class=\"room-assets\">" + assets.map(function (asset) {
                    return "<div class=\"room-asset-row\"><span>" + escapeHtml(asset.device_name) + "</span><span class=\"chip " + statusClass(asset.status) + "\">" + escapeHtml(asset.status) + "</span></div>";
                }).join("") + "</div>" +
                "</article>";
        }).join("");
    }

    async function renderSnapshots() {
        const target = document.getElementById("snapshots-grid");
        if (!target) {
            return;
        }
        const payload = await api("/api/snapshots");
        const snapshots = payload?.snapshots || [];
        if (snapshots.length === 0) {
            target.innerHTML = "<div class=\"empty-canvas\">No real snapshot captures are available from storage yet.</div>";
            return;
        }
        target.innerHTML = snapshots.map(function (snapshot) {
            const url = snapshot.snapshot_url || snapshot.file_path || "";
            const media = url
                ? "<img src=\"" + escapeHtml(url) + "\" alt=\"Snapshot from " + escapeHtml(snapshot.device_name) + "\" loading=\"lazy\">"
                : "<div class=\"snapshot-missing\">No media URL</div>";
            return "<article class=\"snapshot-card\">" +
                "<a class=\"snapshot-media\" href=\"" + escapeHtml(url || "#") + "\" target=\"_blank\" rel=\"noopener\">" + media + "</a>" +
                "<div class=\"snapshot-meta\">" +
                "<h3>" + escapeHtml(snapshot.device_name || "Capture") + "</h3>" +
                "<p>" + escapeHtml(snapshot.room_name || "Unassigned Room") + "</p>" +
                "<p>" + escapeHtml(dateLabel(snapshot.captured_at)) + "</p>" +
                "<span class=\"chip " + statusClass(snapshot.status) + "\">" + escapeHtml(snapshot.status || "Captured") + "</span>" +
                "</div>" +
                "</article>";
        }).join("");
    }

    async function renderReports() {
        const chart = document.getElementById("requests-trending-chart");
        const feedbackList = document.getElementById("feedback-list");
        if (!chart && !feedbackList) {
            return;
        }
        const payload = await api("/api/reports");
        const trend = payload?.requestsTrending || [];
        const feedback = payload?.feedback || [];

        if (chart) {
            if (trend.length === 0) {
                chart.innerHTML = "<div class=\"empty-canvas\">No request trend data has been captured yet.</div>";
            } else {
                const max = Math.max.apply(null, trend.map(function (row) { return Number(row.total || 0); })) || 1;
                chart.innerHTML = trend.map(function (row) {
                    const total = Number(row.total || 0);
                    const height = Math.max(10, Math.round((total / max) * 100));
                    return "<div class=\"trend-bar\"><span style=\"height:" + height + "%\"></span><strong>" + escapeHtml(total) + "</strong><small>" + escapeHtml(row.request_date) + "</small></div>";
                }).join("");
            }
        }

        if (feedbackList) {
            if (feedback.length === 0) {
                feedbackList.innerHTML = "<div class=\"empty-canvas\">No user feedback has been submitted yet.</div>";
                return;
            }
            feedbackList.innerHTML = feedback.map(function (item) {
                return "<article class=\"feedback-card\">" +
                    "<div><h3>" + escapeHtml(item.category || "Feedback") + "</h3><p>" + escapeHtml(item.message) + "</p></div>" +
                    "<aside><span class=\"chip blue\">" + escapeHtml(item.rating ? item.rating + "/5" : "Unrated") + "</span><small>" + escapeHtml(item.user_name || "User") + "</small></aside>" +
                    "</article>";
            }).join("");
        }
    }

    async function renderSupport() {
        const target = document.getElementById("support-ticket-list");
        if (!target) {
            return;
        }
        const payload = await api("/api/support/tickets");
        const tickets = payload?.tickets || [];
        if (tickets.length === 0) {
            target.innerHTML = "<div class=\"empty-canvas\">No support tickets are waiting in the queue.</div>";
            return;
        }
        target.innerHTML = tickets.map(function (ticket) {
            return "<article class=\"support-ticket\">" +
                "<div><h3>" + escapeHtml(ticket.subject) + "</h3><p>" + escapeHtml(ticket.requester_name || ticket.requester_email || "Requester") + "</p></div>" +
                "<span class=\"chip " + statusClass(ticket.priority) + "\">" + escapeHtml(ticket.priority) + "</span>" +
                "<span class=\"chip " + statusClass(ticket.status) + "\">" + escapeHtml(ticket.status) + "</span>" +
                "<time>" + escapeHtml(dateLabel(ticket.created_at)) + "</time>" +
                "</article>";
        }).join("");
    }

    document.addEventListener("DOMContentLoaded", function () {
        const page = document.body.dataset.page;
        const refreshSnapshots = document.getElementById("refresh-snapshots");
        if (refreshSnapshots) {
            refreshSnapshots.addEventListener("click", function () {
                renderSnapshots().catch(console.error);
            });
        }

        Promise.resolve()
            .then(function () {
                if (page === "rooms") {
                    return renderRooms();
                }
                if (page === "snapshots") {
                    return renderSnapshots();
                }
                if (page === "reports") {
                    return renderReports();
                }
                if (page === "support") {
                    return renderSupport();
                }
                return null;
            })
            .catch(function (error) {
                console.error(error);
            });
    });
})();
