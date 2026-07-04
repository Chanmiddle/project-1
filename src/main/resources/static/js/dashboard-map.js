(function () {
    var TOKEN_KEY = "navcomAuthToken";
    var LEGACY_TOKEN_KEYS = ["authToken", "token"];
    var fallbackCenter = [-6.7924, 39.2083];
    var map;
    var accommodationMarkers = [];
    var driverMarkers = [];
    var deviceMarkers = [];
    var refreshInterval = null;

    function authHeaders() {
        var token = [TOKEN_KEY].concat(LEGACY_TOKEN_KEYS).reduce(function (found, key) {
            return found || localStorage.getItem(key) || sessionStorage.getItem(key);
        }, "");
        var headers = {"Accept": "application/json"};
        if (token) {
            headers.Authorization = "Bearer " + token;
        }
        return headers;
    }

    function escapeHtml(value) {
        return String(value ?? "")
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#039;");
    }

    function setText(id, value) {
        var element = document.getElementById(id);
        if (element) element.textContent = value;
    }

    function clearMarkers() {
        accommodationMarkers.forEach(function(m) { map.removeLayer(m); });
        driverMarkers.forEach(function(m) { map.removeLayer(m); });
        deviceMarkers.forEach(function(m) { map.removeLayer(m); });
        accommodationMarkers = [];
        driverMarkers = [];
        deviceMarkers = [];
    }

    async function loadMarkers() {
        var response = await fetch("/api/map/full", {
            credentials: "same-origin",
            headers: authHeaders()
        });

        if (response.status === 401) {
            window.location.assign("/login");
            return;
        }
        if (!response.ok) {
            setText("map-status", "Unable to load live data.");
            return;
        }

        var payload = await response.json();
        var accommodations = Array.isArray(payload.accommodations) ? payload.accommodations : [];
        var drivers = Array.isArray(payload.drivers) ? payload.drivers : [];
        var devices = Array.isArray(payload.devices) ? payload.devices : [];

        clearMarkers();

        var bounds = L.latLngBounds();
        var totalMarkers = 0;

        accommodations.forEach(function(a) {
            var lat = Number(a.latitude), lng = Number(a.longitude);
            if (!Number.isFinite(lat) || !Number.isFinite(lng)) return;
            var color = a.accommodation_type === 'HOTEL' ? '#2563eb' : '#059669';
            var marker = L.circleMarker([lat, lng], { radius: 8, fillColor: color, fillOpacity: 1, color: "#ffffff", weight: 2 }).addTo(map).bindTooltip(String(a.accommodation_name || "Property")).bindPopup('<div style="min-width:180px;font-family:Inter,sans-serif"><strong>' + escapeHtml(a.accommodation_name || "Property") + '</strong><p style="margin:6px 0 0;color:#475569">' + escapeHtml(a.accommodation_type || "") + '</p><p style="margin:4px 0 0;color:#64748b;font-size:12px">' + escapeHtml(a.street_address || a.district || a.region || "") + '</p><p style="margin:4px 0 0;color:#64748b;font-size:12px">' + escapeHtml(a.contact_phone || "") + '</p></div>');
            accommodationMarkers.push(marker);
            bounds.extend([lat, lng]);
            totalMarkers++;
        });

        drivers.forEach(function(d) {
            var lat = Number(d.current_latitude), lng = Number(d.current_longitude);
            if (!Number.isFinite(lat) || !Number.isFinite(lng)) return;
            var status = (d.availability_status || '').toLowerCase();
            var color = status === 'available' ? '#7c3aed' : status === 'assigned' ? '#f59e0b' : '#6b7280';
            var marker = L.circleMarker([lat, lng], { radius: 7, fillColor: color, fillOpacity: 1, color: "#ffffff", weight: 2 }).addTo(map).bindTooltip(String(d.first_name || 'Driver') + ' ' + String(d.last_name || '')).bindPopup('<div style="min-width:180px;font-family:Inter,sans-serif"><strong>' + escapeHtml(d.first_name || '') + ' ' + escapeHtml(d.last_name || '') + '</strong><p style="margin:6px 0 0;color:#475569">' + escapeHtml(d.vehicle_type || '') + ' - ' + escapeHtml(d.vehicle_registration_number || '') + '</p><p style="margin:4px 0 0;color:#64748b;font-size:12px">' + escapeHtml(d.phone_number || '') + '</p><p style="margin:4px 0 0;font-size:11px;color:' + (status === 'available' ? '#7c3aed' : '#6b7280') + '">' + escapeHtml(d.availability_status || 'Unknown') + '</p></div>');
            driverMarkers.push(marker);
            bounds.extend([lat, lng]);
            totalMarkers++;
        });

        devices.forEach(function(device) {
            var lat = Number(device.latitude), lng = Number(device.longitude);
            if (!Number.isFinite(lat) || !Number.isFinite(lng)) return;
            var normalized = String(device.status || "").toLowerCase();
            var fill = normalized.includes("offline") ? "#6b7280" : normalized.includes("warning") ? "#f59e0b" : "#3ea175";
            var marker = L.circleMarker([lat, lng], { radius: 6, fillColor: fill, fillOpacity: 1, color: "#ffffff", weight: 2 }).addTo(map).bindTooltip(String(device.device_name || "Device")).bindPopup('<div style="min-width:180px;font-family:Inter,sans-serif"><strong>' + escapeHtml(device.device_name || "Device") + '</strong><p style="margin:6px 0 0;color:#475569">Status: ' + escapeHtml(device.status || "Unknown") + '</p></div>');
            deviceMarkers.push(marker);
            bounds.extend([lat, lng]);
            totalMarkers++;
        });

        if (totalMarkers > 0) {
            map.fitBounds(bounds, {padding: [38, 38]});
            setText("map-status", totalMarkers + " live markers (" + accommodations.length + " properties, " + drivers.length + " drivers, " + devices.length + " devices)");
        } else {
            setText("map-status", "No coordinates available yet.");
        }
        setText("geo-latitude", bounds.getCenter().lat.toFixed(5));
        setText("geo-longitude", bounds.getCenter().lng.toFixed(5));
    }

    window.loadDashboardMarkers = function () {
        loadMarkers().catch(function(error) {
            console.error(error);
            setText("map-status", "Marker refresh failed.");
        });
    };

    window.initDashboardMap = function () {
        var mapElement = document.getElementById("dashboard-map");
        if (!mapElement) return;

        map = L.map(mapElement, { center: fallbackCenter, zoom: 12, zoomControl: true });
        L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", { maxZoom: 19, attribution: "&copy; OpenStreetMap contributors" }).addTo(map);

        setText("geo-permission", "Live database");
        loadMarkers().catch(function(error) {
            console.error(error);
            setText("map-status", "Marker sync failed.");
        });

        if (refreshInterval) clearInterval(refreshInterval);
        refreshInterval = setInterval(function() { loadMarkers().catch(function() {}); }, 15000);
    };
})();
