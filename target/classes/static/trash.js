const apiUrl = "/api/tickets";
const trashContainer = document.querySelector("#trash");
const message = document.querySelector("#message");
const refreshButton = document.querySelector("#refresh-button");

refreshButton.addEventListener("click", loadTrash);

async function loadTrash() {
    const result = await request(`${apiUrl}/trash`);
    if (!result.ok) {
        return;
    }

    renderTrash(result.data);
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
                <span class="status">${escapeHtml(ticket.statusLabel)}</span>
            </header>
            <p>${escapeHtml(ticket.description)}</p>
            <div class="details">
                <span><strong>ID:</strong> ${ticket.id}</span>
                <span><strong>Solicitante:</strong> ${escapeHtml(ticket.requesterName)}</span>
                <span><strong>Técnico:</strong> ${escapeHtml(ticket.technicianName || "Sin asignar")}</span>
                <span><strong>Estado:</strong> ${escapeHtml(ticket.statusLabel)}</span>
            </div>
            <div class="actions">
                <button type="button">Restaurar</button>
                <button type="button" class="danger">Eliminar definitivamente</button>
            </div>
        `;

        const [restoreButton, deleteButton] = card.querySelectorAll("button");
        restoreButton.addEventListener("click", () => restoreTicket(ticket.id));
        deleteButton.addEventListener("click", () => deleteTicket(ticket.id));

        trashContainer.appendChild(card);
    });
}

async function restoreTicket(ticketId) {
    const result = await request(`${apiUrl}/${ticketId}/restore`, { method: "POST" });
    if (result.ok) {
        showMessage(result.data.message, "success");
        await loadTrash();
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
        await loadTrash();
    }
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

loadTrash();
