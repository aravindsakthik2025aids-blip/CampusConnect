const CAMPUSCONNECT_API = window.CAMPUSCONNECT_API_BASE_URL.replace(/\/+$/, "");
const CAMPUSCONNECT_SESSION_KEY = "campusconnect.session";

function getSession() {
    try {
        return JSON.parse(sessionStorage.getItem(CAMPUSCONNECT_SESSION_KEY) || "null");
    } catch {
        return null;
    }
}

function saveSession(session) {
    sessionStorage.setItem(CAMPUSCONNECT_SESSION_KEY, JSON.stringify(session));
}

function clearSession() {
    sessionStorage.removeItem(CAMPUSCONNECT_SESSION_KEY);
}

async function logout() {
    try {
        await apiRequest("/users/logout", { method: "POST" });
    } catch (error) {
        window.alert(error.message);
    } finally {
        clearSession();
        window.location.href = "index.html";
    }
}

async function apiRequest(path, options = {}) {
    const headers = new Headers(options.headers || {});
    const session = getSession();
    if (session?.accessToken) {
        headers.set("Authorization", `Bearer ${session.accessToken}`);
    }
    if (options.body !== undefined) {
        headers.set("Content-Type", "application/json");
    }

    let response;
    try {
        response = await fetch(`${CAMPUSCONNECT_API}${path}`, {
            ...options,
            headers,
            body: options.body === undefined ? undefined : JSON.stringify(options.body)
        });
    } catch {
        throw new Error("Cannot reach the backend. Start it with .\\mvnw.cmd spring-boot:run.");
    }

    const responseText = await response.text();
    let result = null;
    if (responseText) {
        try {
            result = JSON.parse(responseText);
        } catch {
            result = { message: responseText };
        }
    }
    if (!response.ok) {
        if (response.status === 401) {
            clearSession();
        }
        throw new Error(result?.message || `Request failed (${response.status})`);
    }
    return result;
}

function requireSession(role) {
    const session = getSession();
    if (!session?.accessToken || (role && session.user?.role !== role)) {
        window.location.href = "login.html";
        return null;
    }
    return session;
}

document.addEventListener("DOMContentLoaded", () => {
    const session = getSession();
    const navContainer = document.querySelector("nav .container");
    if (!session?.user || !navContainer) return;

    navContainer.querySelectorAll("a[href]").forEach(link => {
        const href = link.getAttribute("href");
        link.hidden = href === "login.html"
            || href === "signup.html"
            || (href === "my-registrations.html" && session.user.role !== "STUDENT")
            || (href === "organizer-dashboard.html" && session.user.role !== "ORGANIZER");
    });

    const controls = document.createElement("div");
    controls.className = "ms-auto d-flex align-items-center gap-2";
    const userName = document.createElement("span");
    userName.className = "text-white d-none d-md-inline";
    userName.textContent = session.user.name;
    const signOut = document.createElement("button");
    signOut.type = "button";
    signOut.className = "btn btn-outline-light";
    signOut.textContent = "Log out";
    signOut.addEventListener("click", logout);
    controls.append(userName, signOut);
    navContainer.append(controls);
});
