const isLocalFrontend = ["", "localhost", "127.0.0.1"].includes(window.location.hostname);
const apiOrigin = isLocalFrontend && window.location.port !== "8080"
    ? `${window.location.protocol === "file:" ? "http:" : window.location.protocol}//${window.location.hostname || "localhost"}:8080`
    : window.location.origin;

window.CAMPUSCONNECT_API_BASE_URL =
    window.CAMPUSCONNECT_API_BASE_URL || `${apiOrigin}/api`;
