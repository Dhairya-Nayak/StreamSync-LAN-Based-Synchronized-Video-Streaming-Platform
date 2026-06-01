document.addEventListener("DOMContentLoaded", function () {
    const config = window.roomConfig;
    const video = document.getElementById("videoPlayer");
    const participantCount = document.getElementById("participantCount");
    const participantList = document.getElementById("participantList");
    const chatMessages = document.getElementById("chatMessages");
    const chatForm = document.getElementById("chatForm");
    const chatInput = document.getElementById("chatInput");

    if (!config || !video) {
        return;
    }

    let suppressEvents = false;

    if (Hls.isSupported()) {
        const hls = new Hls();
        hls.loadSource(config.videoUrl);
        hls.attachMedia(video);

        hls.on(Hls.Events.MANIFEST_PARSED, function () {
            if (typeof config.initialTime === "number") {
                video.currentTime = config.initialTime;
            }

            if (config.role !== "HOST") {
                video.controls = false;
            }

            if (config.role === "VIEWER" && config.initialState === "PLAYING") {
                video.play().catch(() => {});
            }
        });

        hls.on(Hls.Events.ERROR, function (event, data) {
            console.error("HLS error:", data);
        });
    } else if (video.canPlayType("application/vnd.apple.mpegurl")) {
        video.src = config.videoUrl;
    } else {
        alert("HLS is not supported in this browser.");
    }

    const protocol = window.location.protocol === "https:" ? "wss" : "ws";
    const socket = new WebSocket(
        `${protocol}://${window.location.host}/ws/room?roomId=${encodeURIComponent(config.roomId)}&sessionId=${encodeURIComponent(config.sessionId)}&role=${encodeURIComponent(config.role)}&displayName=${encodeURIComponent(config.displayName || "")}`
    );

    function sendSyncMessage(type) {
        if (config.role !== "HOST") {
            return;
        }

        if (socket.readyState !== WebSocket.OPEN) {
            return;
        }

        const payload = {
            type: type,
            roomId: config.roomId,
            time: video.currentTime,
            state: video.paused ? "PAUSED" : "PLAYING",
            senderRole: config.role
        };

        socket.send(JSON.stringify(payload));
    }

    function requestParticipantRefresh() {
        if (socket.readyState !== WebSocket.OPEN) {
            return;
        }

        socket.send(JSON.stringify({
            type: "PARTICIPANT_REFRESH",
            roomId: config.roomId,
            time: 0,
            state: "PAUSED",
            senderRole: config.role
        }));
    }

    function renderParticipants(msg) {
        if (!participantCount || !participantList) {
            return;
        }

        participantCount.textContent = msg.totalCount ?? 0;
        participantList.innerHTML = "";

        if (msg.participants && msg.participants.length > 0) {
            msg.participants.forEach(name => {
                const li = document.createElement("li");
                const span = document.createElement("span");
                span.className = "dropdown-item";
                span.textContent = name;
                li.appendChild(span);
                participantList.appendChild(li);
            });
        } else {
            const li = document.createElement("li");
            const span = document.createElement("span");
            span.className = "dropdown-item text-muted";
            span.textContent = "No participants";
            li.appendChild(span);
            participantList.appendChild(li);
        }
    }

    function showToast(message) {
        const toastContainer = document.getElementById("toastContainer");
        if (!toastContainer) {
            return;
        }

        const toastEl = document.createElement("div");
        toastEl.className = "toast align-items-center text-bg-primary border-0";
        toastEl.setAttribute("role", "alert");
        toastEl.setAttribute("aria-live", "assertive");
        toastEl.setAttribute("aria-atomic", "true");

        toastEl.innerHTML = `
            <div class="d-flex">
                <div class="toast-body">${message}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>
        `;

        toastContainer.appendChild(toastEl);

        const toast = new bootstrap.Toast(toastEl, { delay: 2500 });
        toast.show();

        toastEl.addEventListener("hidden.bs.toast", () => {
            toastEl.remove();
        });
    }

    function appendChatMessage(senderName, senderRole, content) {
        if (!chatMessages) {
            return;
        }

        const messageDiv = document.createElement("div");
        messageDiv.className = "mb-2 p-2 rounded chat-message";

        const roleBadge = senderRole === "HOST"
            ? `<span class="badge bg-danger ms-2">HOST</span>`
            : `<span class="badge bg-info text-dark ms-2">VIEWER</span>`;

        messageDiv.innerHTML = `
            <div><strong>${senderName}</strong> ${roleBadge}</div>
            <div>${content}</div>
        `;

        chatMessages.appendChild(messageDiv);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    video.addEventListener("play", function () {
        if (!suppressEvents) {
            sendSyncMessage("PLAY");
        }
    });

    video.addEventListener("pause", function () {
        if (!suppressEvents) {
            sendSyncMessage("PAUSE");
        }
    });

    video.addEventListener("seeked", function () {
        if (!suppressEvents) {
            sendSyncMessage("SEEK");
        }
    });

    setInterval(function () {
        if (config.role === "HOST") {
            sendSyncMessage("SYNC");
        }
    }, 4000);

    if (chatForm && chatInput) {
        chatForm.addEventListener("submit", function (event) {
            event.preventDefault();

            const content = chatInput.value.trim();
            if (!content || socket.readyState !== WebSocket.OPEN) {
                return;
            }

            socket.send(JSON.stringify({
                type: "CHAT",
                roomId: config.roomId,
                senderName: config.displayName || "Unknown",
                senderRole: config.role,
                content: content
            }));

            chatInput.value = "";
        });
    }

    socket.onmessage = function (event) {
        const msg = JSON.parse(event.data);

        if (msg.type === "PARTICIPANT_UPDATE") {
            renderParticipants(msg);
            return;
        }

        if (msg.type === "PARTICIPANT_TOAST") {
            showToast(msg.message);
            return;
        }

        if (msg.type === "CHAT") {
            appendChatMessage(msg.senderName, msg.senderRole, msg.content);
            return;
        }

        if (config.role === "HOST") {
            return;
        }

        suppressEvents = true;

        const targetTime = msg.time || 0;
        const drift = Math.abs(video.currentTime - targetTime);

        if (drift > 1.5) {
            video.currentTime = targetTime;
        }

        if (msg.state === "PLAYING" && video.paused) {
            video.play().catch(() => {});
        } else if (msg.state === "PAUSED" && !video.paused) {
            video.pause();
        }

        setTimeout(() => {
            suppressEvents = false;
        }, 200);
    };

    socket.onopen = function () {
        console.log("WebSocket connected");
        requestParticipantRefresh();
    };

    socket.onclose = function () {
        console.log("WebSocket disconnected");
    };

    socket.onerror = function (error) {
        console.error("WebSocket error:", error);
    };
});