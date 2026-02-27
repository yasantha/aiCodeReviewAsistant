const state = {
    token: localStorage.getItem("jwt") || "",
    projects: [],
    submissions: []
};

const byId = (id) => document.getElementById(id);
const out = (value) => {
    byId("output").textContent = typeof value === "string" ? value : JSON.stringify(value, null, 2);
};

function authInput() {
    return {
        email: byId("email").value.trim(),
        password: byId("password").value
    };
}

function validateAuthInput() {
    const { email, password } = authInput();
    if (!email) {
        throw new Error("Email is required");
    }
    if (!email.includes("@")) {
        throw new Error("Enter a valid email address");
    }
    if (!password || password.length < 8) {
        throw new Error("Password must be at least 8 characters");
    }
}

function setAuthState() {
    byId("authState").textContent = state.token ? "Authenticated" : "Not authenticated";
}

async function api(path, method = "GET", body = null) {
    const headers = { "Content-Type": "application/json" };
    if (state.token) {
        headers["Authorization"] = `Bearer ${state.token}`;
    }
    const res = await fetch(path, {
        method,
        headers,
        body: body ? JSON.stringify(body) : null
    });
    const text = await res.text();
    let payload = null;
    if (text) {
        try {
            payload = JSON.parse(text);
        } catch (e) {
            payload = { message: text };
        }
    }
    if (!res.ok) {
        throw new Error(payload?.error || payload?.message || `${res.status} ${res.statusText}`);
    }
    return payload;
}

function selectedProjectId() {
    return Number(byId("projectSelect").value);
}

function selectedSubmissionId() {
    return Number(byId("submissionSelect").value);
}

function renderProjects() {
    const select = byId("projectSelect");
    select.innerHTML = "";
    for (const project of state.projects) {
        const option = document.createElement("option");
        option.value = String(project.id);
        option.textContent = `${project.id} - ${project.name}`;
        select.appendChild(option);
    }
}

function renderSubmissions() {
    const select = byId("submissionSelect");
    select.innerHTML = "";
    for (const submission of state.submissions) {
        const option = document.createElement("option");
        option.value = String(submission.submissionId);
        option.textContent = `v${submission.version} (#${submission.submissionId}) ${submission.status}`;
        select.appendChild(option);
    }
}

async function refreshProjects() {
    state.projects = await api("/api/projects");
    renderProjects();
    out(state.projects);
}

async function loadHistory() {
    const projectId = selectedProjectId();
    state.submissions = await api(`/api/projects/${projectId}/submissions`);
    renderSubmissions();
    out(state.submissions);
}

async function pollReview(submissionId) {
    for (let i = 0; i < 20; i++) {
        const review = await api(`/api/submissions/${submissionId}/review`);
        out(review);
        if (review.submissionStatus === "COMPLETED" || review.submissionStatus === "FAILED") {
            return;
        }
        await new Promise((r) => setTimeout(r, 2500));
    }
    out("Polling timeout. Try Get Review again.");
}

byId("registerBtn").addEventListener("click", async () => {
    try {
        validateAuthInput();
        const { email, password } = authInput();
        const payload = await api("/api/auth/register", "POST", {
            email,
            password,
            role: "USER"
        });
        state.token = payload.token;
        localStorage.setItem("jwt", state.token);
        setAuthState();
        out(payload);
    } catch (e) {
        const msg = String(e.message || "");
        if (msg.toLowerCase().includes("already in use")) {
            out("Email already registered. Click Login instead.");
            return;
        }
        out(msg);
    }
});

byId("loginBtn").addEventListener("click", async () => {
    try {
        validateAuthInput();
        const { email, password } = authInput();
        const payload = await api("/api/auth/login", "POST", {
            email,
            password
        });
        state.token = payload.token;
        localStorage.setItem("jwt", state.token);
        setAuthState();
        out(payload);
    } catch (e) {
        out(e.message);
    }
});

byId("logoutBtn").addEventListener("click", () => {
    state.token = "";
    localStorage.removeItem("jwt");
    setAuthState();
    out("Logged out");
});

byId("createProjectBtn").addEventListener("click", async () => {
    try {
        const payload = await api("/api/projects", "POST", {
            name: byId("projectName").value,
            description: byId("projectDesc").value
        });
        out(payload);
        await refreshProjects();
    } catch (e) {
        out(e.message);
    }
});

byId("refreshProjectsBtn").addEventListener("click", async () => {
    try {
        await refreshProjects();
    } catch (e) {
        out(e.message);
    }
});

byId("submitCodeBtn").addEventListener("click", async () => {
    try {
        const projectId = selectedProjectId();
        const payload = await api(`/api/projects/${projectId}/submissions`, "POST", {
            language: byId("language").value,
            code: byId("codeInput").value
        });
        out(payload);
    } catch (e) {
        out(e.message);
    }
});

byId("submitBitbucketBtn").addEventListener("click", async () => {
    try {
        const projectId = selectedProjectId();
        const payload = await api(`/api/projects/${projectId}/submissions/bitbucket`, "POST", {
            repoUrl: byId("repoUrl").value,
            branch: byId("branch").value,
            subPath: byId("subPath").value,
            username: byId("bbUser").value,
            appPassword: byId("bbPass").value
        });
        out(payload);
    } catch (e) {
        out(e.message);
    }
});

byId("loadHistoryBtn").addEventListener("click", async () => {
    try {
        await loadHistory();
    } catch (e) {
        out(e.message);
    }
});

byId("getReviewBtn").addEventListener("click", async () => {
    try {
        const submissionId = selectedSubmissionId();
        const payload = await api(`/api/submissions/${submissionId}/review`);
        out(payload);
    } catch (e) {
        out(e.message);
    }
});

byId("pollReviewBtn").addEventListener("click", async () => {
    try {
        const submissionId = selectedSubmissionId();
        await pollReview(submissionId);
    } catch (e) {
        out(e.message);
    }
});

byId("compareBtn").addEventListener("click", async () => {
    try {
        if (state.submissions.length < 2) {
            throw new Error("Load history with at least 2 submissions");
        }
        const sorted = [...state.submissions].sort((a, b) => b.version - a.version);
        const toId = sorted[0].submissionId;
        const fromId = sorted[1].submissionId;
        const payload = await api(`/api/reviews/compare?fromSubmissionId=${fromId}&toSubmissionId=${toId}`);
        out(payload);
    } catch (e) {
        out(e.message);
    }
});

setAuthState();
