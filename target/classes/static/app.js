const apiUrl = "/api/tickets";
const form = document.querySelector("#ticket-form");
const ticketsContainer = document.querySelector("#tickets");
const trashContainer = document.querySelector("#trash");
const message = document.querySelector("#message");
const refreshButton = document.querySelector("#refresh-button");
const titleInput = document.querySelector("#title");
const descriptionInput = document.querySelector("#description");
const requesterInput = document.querySelector("#requesterName");

const actions = [
    { key: "assign", label: "Asignar técnico", endpoint: "assign", method: assignTechnician },
    { key: "start", label: "Iniciar atención", endpoint: "start" },
    { key: "pause", label: "Pausar", endpoint: "pause", method: pauseTicket, className: "warning" },
    { key: "resume", label: "Reanudar", endpoint: "resume" },
    { key: "resolve", label: "Resolver", endpoint: "resolve" },
    { key: "close", label: "Cerrar", endpoint: "close" },
    { key: "reopen", label: "Reabrir", endpoint: "reopen" },
    { key: "cancel", label: "Cancelar", endpoint: "cancel", className: "danger" },
    { key: "trash", label: "Enviar a papelera", endpoint: "trash", className: "warning" }
];

const actionsByStatus = {
    OPEN: ["assign", "cancel"],
    ASSIGNED: ["start", "cancel"],
    IN_PROGRESS: ["pause", "resolve", "cancel"],
    ON_HOLD: ["resume", "cancel"],
    RESOLVED: ["close", "reopen"],
    CLOSED: ["trash"],
    CANCELLED: ["trash"]
};

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const payload = {
        title: titleInput.value,
        description: descriptionInput.value,
        requesterName: requesterInput.value
    };

    const result = await request(apiUrl, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
    });

    if (result.ok) {
        form.reset();
        showMessage(result.data.message, "success");
        await loadData();
    }
});

refreshButton.addEventListener("click", loadData);

async function loadData() {
    const [ticketsResult, trashResult] = await Promise.all([
        request(apiUrl),
        request(`${apiUrl}/trash`)
    ]);

    if (!ticketsResult.ok || !trashResult.ok) {
        return;
    }

    renderTickets(ticketsResult.data);
    renderTrash(trashResult.data);
}

function renderTickets(tickets) {
    ticketsContainer.innerHTML = "";

    if (tickets.length === 0) {
        ticketsContainer.innerHTML = '<div class="empty">Aún no hay tickets registrados.</div>';
        return;
    }

    tickets.forEach((ticket) => {
        const card = document.createElement("article");
        card.className = "ticket-card";
        card.innerHTML = `
            <header>
                <div>
                    <span class="ticket-id">#${ticket.id}</span>
                    <h3>${escapeHtml(ticket.title)}</h3>
                </div>
                <span class="status">${ticket.statusLabel}</span>
            </header>
            <p>${escapeHtml(ticket.description)}</p>
            <div class="details">
                <span><strong>Solicitante:</strong> ${escapeHtml(ticket.requesterName)}</span>
                <span><strong>Técnico:</strong> ${escapeHtml(ticket.technicianName || "Sin asignar")}</span>
                ${ticket.pauseReason ? `<span><strong>Motivo de pausa:</strong> ${escapeHtml(ticket.pauseReason)}</span>` : ""}
            </div>
            <div class="actions"></div>
        `;

        const actionBox = card.querySelector(".actions");
        const availableActions = getAvailableActions(ticket.status);

        if (availableActions.length === 0) {
            actionBox.innerHTML = `<p class="state-message">${terminalMessage(ticket.status)}</p>`;
        }

        availableActions.forEach((action) => {
            const button = document.createElement("button");
            button.type = "button";
            button.textContent = action.label;
            if (action.className) {
                button.classList.add(action.className);
            }
            button.addEventListener("click", () => runAction(ticket.id, action));
            actionBox.appendChild(button);
        });

        ticketsContainer.appendChild(card);
    });
}

function renderTrash(tickets) {
    trashContainer.innerHTML = "";

    if (tickets.length === 0) {
        trashContainer.innerHTML = '<div class="empty">La papelera está vacía.</div>';
        return;
    }

    tickets.forEach((ticket) => {
        const card = document.createElement("article");
        card.className = "ticket-card trash-card";
        card.innerHTML = `
            <header>
                <div>
                    <span class="ticket-id">#${ticket.id}</span>
                    <h3>${escapeHtml(ticket.title)}</h3>
                </div>
                <span class="status">${escapeHtml(ticket.previousStatusLabel || ticket.statusLabel)}</span>
            </header>
            <p>${escapeHtml(ticket.description)}</p>
            <div class="details">
                <span><strong>Solicitante:</strong> ${escapeHtml(ticket.requesterName)}</span>
                <span><strong>Técnico:</strong> ${escapeHtml(ticket.technicianName || "Sin asignar")}</span>
                <span><strong>Estado anterior:</strong> ${escapeHtml(ticket.previousStatusLabel || ticket.statusLabel)}</span>
            </div>
            <div class="actions"></div>
        `;

        const actionBox = card.querySelector(".actions");
        actionBox.appendChild(createTrashButton("Restaurar", () => restoreTicket(ticket.id)));
        actionBox.appendChild(createTrashButton("Eliminar definitivamente", () => deleteTicket(ticket.id), "danger"));
        trashContainer.appendChild(card);
    });
}

function createTrashButton(label, handler, className) {
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = label;
    if (className) {
        button.classList.add(className);
    }
    button.addEventListener("click", handler);
    return button;
}

function getAvailableActions(status) {
    const actionKeys = actionsByStatus[status] || [];
    return actions.filter((action) => actionKeys.includes(action.key));
}

function terminalMessage(status) {
    if (status === "CLOSED") {
        return "Este ticket está cerrado y no admite más acciones.";
    }
    if (status === "CANCELLED") {
        return "Este ticket está cancelado y no admite más acciones.";
    }
    return "No hay acciones disponibles para este estado.";
}

async function runAction(ticketId, action) {
    const options = action.method
        ? action.method()
        : { method: "POST" };

    if (!options) {
        return;
    }

    const result = await request(`${apiUrl}/${ticketId}/${action.endpoint}`, options);
    if (result.ok) {
        showMessage(result.data.message, "success");
        await loadData();
    }
}

async function restoreTicket(ticketId) {
    const result = await request(`${apiUrl}/${ticketId}/restore`, { method: "POST" });
    if (result.ok) {
        showMessage(result.data.message, "success");
        await loadData();
    }
}

async function deleteTicket(ticketId) {
    const confirmed = confirm("¿Deseas eliminar definitivamente este ticket? Esta acción no se puede deshacer.");
    if (!confirmed) {
        return;
    }

    const result = await request(`${apiUrl}/${ticketId}`, { method: "DELETE" });
    if (result.ok) {
        showMessage(result.data.message, "success");
        await loadData();
    }
}

function assignTechnician() {
    const technicianName = prompt("Nombre del técnico:");
    if (!technicianName || technicianName.trim() === "") {
        showMessage("Debes ingresar el nombre del técnico.", "error");
        return null;
    }
    return {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ technicianName: technicianName.trim() })
    };
}

function pauseTicket() {
    const reason = prompt("Motivo de pausa:");
    if (!reason || reason.trim() === "") {
        showMessage("Debes ingresar el motivo de pausa.", "error");
        return null;
    }
    return {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ reason: reason.trim() })
    };
}

async function request(url, options = {}) {
    try {
        const response = await fetch(url, options);
        const data = await response.json();
        if (!response.ok) {
            showMessage(data.message || "No se pudo completar la operación.", "error");
            return { ok: false, data };
        }
        return { ok: true, data };
    } catch (error) {
        showMessage("No se pudo conectar con el servidor.", "error");
        return { ok: false, data: null };
    }
}

function showMessage(text, type) {
    message.textContent = text;
    message.className = `message ${type}`;
}

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

loadData();
