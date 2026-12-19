const API_BASE = "http://localhost:8080/api";
const STATES = ["Recibido", "En reparación", "Listo", "Entregado"];

let currentStateFilter = "";
let ordersCache = [];

// Elementos DOM
const viewList = document.getElementById("viewList");
const viewNew = document.getElementById("viewNew");
const tabList = document.getElementById("tabList");
const tabNew = document.getElementById("tabNew");
const alertBox = document.getElementById("alertBox");
const ordersBody = document.getElementById("ordersBody");
const searchInput = document.getElementById("searchInput");

// Navegación entre pantallas
function showView(view) {
    hideAlert();
    if (view === "new") {
        viewList.classList.add("hidden");
        viewNew.classList.remove("hidden");
        tabNew.classList.replace("btn-outline", "btn-primary");
        tabList.classList.replace("btn-primary", "btn-outline");
    } else {
        viewNew.classList.add("hidden");
        viewList.classList.remove("hidden");
        tabList.classList.replace("btn-outline", "btn-primary");
        tabNew.classList.replace("btn-primary", "btn-outline");
        loadOrders();
    }
}

tabList.addEventListener("click", () => showView("list"));
tabNew.addEventListener("click", () => showView("new"));
document.getElementById("btnCancelNew").addEventListener("click", () => showView("list"));

function showAlert(message, type = "error") {
    alertBox.textContent = message;
    alertBox.className = `alert ${type}`;
}

function hideAlert() {
    alertBox.className = "alert hidden";
}

function formatMoney(value) {
    if (value === null || value === undefined) return "—";
    return Number(value).toFixed(2).replace(".", ",") + " €";
}

function formatDate(iso) {
    if (!iso) return "—";
    return new Date(iso).toLocaleDateString("es-ES", {
        day: "2-digit", month: "2-digit", year: "2-digit",
        hour: "2-digit", minute: "2-digit"
    });
}

// Cargar listado de órdenes
async function loadOrders() {
    const params = new URLSearchParams();
    if (currentStateFilter) params.set("state", currentStateFilter);
    const q = searchInput.value.trim();
    if (q) params.set("q", q);

    try {
        const res = await fetch(`${API_BASE}/orders?${params.toString()}`);
        if (!res.ok) throw new Error("No se pudieron cargar las órdenes.");
        ordersCache = await res.json();
        renderOrders(ordersCache);
    } catch (err) {
        showAlert("Error de conexión con la API. Verificá que Spring Boot esté corriendo en el puerto 8080.");
    }
}

function renderOrders(orders) {
    // KPIs
    document.getElementById("kpiTotal").textContent = orders.length;
    document.getElementById("kpiActive").textContent = orders.filter(
        o => o.state === "Recibido" || o.state === "En reparación"
    ).length;
    document.getElementById("kpiReady").textContent = orders.filter(o => o.state === "Listo").length;

    const totalDebt = orders.reduce((acc, o) => acc + (o.balanceDue ? Number(o.balanceDue) : 0), 0);
    document.getElementById("kpiBalance").textContent = formatMoney(totalDebt);

    if (orders.length === 0) {
        ordersBody.innerHTML = `<tr><td colspan="10" class="empty">No hay órdenes que coincidan con el filtro.</td></tr>`;
        return;
    }

    ordersBody.innerHTML = orders.map(o => {
        const balance = o.balanceDue !== null ? Number(o.balanceDue) : null;
        const balanceClass = balance === null ? "" : (balance > 0 ? "debt" : "paid");

        const stateOptions = STATES.map(st =>
            `<option value="${st}" ${st === o.state ? "selected" : ""}>${st}</option>`
        ).join("");

        return `
            <tr>
                <td><strong>#${o.idOrder}</strong></td>
                <td>${formatDate(o.dateEntry)}</td>
                <td>
                    <strong>${o.clientName}</strong><br>
                    <small class="subtitle">${o.telephone}</small>
                </td>
                <td>
                    ${o.brand} ${o.model}<br>
                    <small class="subtitle">${o.imei ? "IMEI: " + o.imei : ""}</small>
                </td>
                <td>${o.description}</td>
                <td>
                    <select onchange="changeOrderState(${o.idOrder}, this.value)">
                        ${stateOptions}
                    </select>
                </td>
                <td>${formatMoney(o.budget)}</td>
                <td>${formatMoney(o.amountPaid)}</td>
                <td class="${balanceClass}">${formatMoney(o.balanceDue)}</td>
                <td>
                    <button class="btn btn-outline btn-sm" onclick="openPaymentModal(${o.idOrder})">
                        Cobrar / Presup.
                    </button>
                </td>
            </tr>
        `;
    }).join("");
}

// Filtros y búsqueda
document.querySelectorAll("#stateFilters .pill").forEach(btn => {
    btn.addEventListener("click", () => {
        document.querySelectorAll("#stateFilters .pill").forEach(p => p.classList.remove("active"));
        btn.classList.add("active");
        currentStateFilter = btn.dataset.state;
        loadOrders();
    });
});

let searchTimer;
searchInput.addEventListener("input", () => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(loadOrders, 250);
});
document.getElementById("btnRefresh").addEventListener("click", loadOrders);

// Cambiar estado (PATCH /api/orders/{id}/state)
async function changeOrderState(idOrder, newState) {
    hideAlert();
    try {
        const res = await fetch(`${API_BASE}/orders/${idOrder}/state`, {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ state: newState })
        });
        const data = await res.json();
        if (!res.ok) {
            showAlert(data.error || "No se pudo cambiar el estado.");
            loadOrders(); // Revertir el select al estado real en BBDD
            return;
        }
        showAlert(`Orden #${idOrder} actualizada a "${newState}".`, "success");
        loadOrders();
    } catch {
        showAlert("Error de red al actualizar el estado.");
        loadOrders();
    }
}

// Búsqueda de cliente existente por teléfono en Nueva Orden
const phoneInput = document.getElementById("telephone");
const clientNameInput = document.getElementById("clientName");
const existingDeviceBox = document.getElementById("existingDeviceBox");
const existingDeviceSelect = document.getElementById("existingDeviceSelect");
const newDeviceFields = document.getElementById("newDeviceFields");
const clientLookupHint = document.getElementById("clientLookupHint");

async function lookupClientByPhone() {
    const phone = phoneInput.value.trim();
    if (!phone) return;

    try {
        const res = await fetch(`${API_BASE}/clients/by-phone/${encodeURIComponent(phone)}`);
        if (res.status === 404) {
            clientLookupHint.textContent = "Cliente nuevo: completá su nombre y los datos del equipo.";
            existingDeviceBox.classList.add("hidden");
            existingDeviceSelect.value = "";
            newDeviceFields.classList.remove("hidden");
            return;
        }
        if (!res.ok) return;

        const client = await res.json();
        clientNameInput.value = client.name;
        clientLookupHint.textContent = `Cliente encontrado (${client.devices.length} equipo/s registrado/s).`;

        if (client.devices.length > 0) {
            existingDeviceSelect.innerHTML =
                `<option value="">+ Registrar un equipo nuevo</option>` +
                client.devices.map(d =>
                    `<option value="${d.idDevice}">${d.brand} ${d.model}${d.imei ? " — IMEI: " + d.imei : ""}</option>`
                ).join("");
            existingDeviceBox.classList.remove("hidden");
        } else {
            existingDeviceBox.classList.add("hidden");
        }
    } catch {
        clientLookupHint.textContent = "No se pudo verificar el teléfono en este momento.";
    }
}

document.getElementById("btnLookupPhone").addEventListener("click", lookupClientByPhone);
phoneInput.addEventListener("blur", lookupClientByPhone);

existingDeviceSelect.addEventListener("change", () => {
    if (existingDeviceSelect.value) {
        newDeviceFields.classList.add("hidden");
    } else {
        newDeviceFields.classList.remove("hidden");
    }
});

// Guardar nueva orden (POST /api/orders)
document.getElementById("newOrderForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    hideAlert();

    const selectedDeviceId = existingDeviceSelect.value ? Number(existingDeviceSelect.value) : null;
    const budgetVal = document.getElementById("budget").value;
    const paidVal = document.getElementById("amountPaid").value;

    const payload = {
        clientName: clientNameInput.value.trim(),
        telephone: phoneInput.value.trim(),
        idDevice: selectedDeviceId,
        brand: selectedDeviceId ? null : document.getElementById("brand").value.trim(),
        model: selectedDeviceId ? null : document.getElementById("model").value.trim(),
        imei: selectedDeviceId ? null : document.getElementById("imei").value.trim(),
        description: document.getElementById("description").value.trim(),
        budget: budgetVal !== "" ? Number(budgetVal) : null,
        amountPaid: paidVal !== "" ? Number(paidVal) : 0
    };

    try {
        const res = await fetch(`${API_BASE}/orders`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (!res.ok) {
            showAlert(data.error || "Revisá los datos ingresados.");
            return;
        }

        e.target.reset();
        existingDeviceBox.classList.add("hidden");
        newDeviceFields.classList.remove("hidden");
        clientLookupHint.textContent = "Si el cliente ya vino antes, sus datos se cargarán solos.";
        showView("list");
        showAlert(`Orden #${data.idOrder} registrada correctamente.`, "success");
    } catch {
        showAlert("Error de conexión al guardar la orden.");
    }
});

// Modal de presupuesto y pagos (PATCH /api/orders/{id}/payment)
const paymentModal = document.getElementById("paymentModal");

function openPaymentModal(idOrder) {
    const order = ordersCache.find(o => o.idOrder === idOrder);
    if (!order) return;

    document.getElementById("modalOrderId").value = order.idOrder;
    document.getElementById("modalTitle").textContent = `Orden #${order.idOrder} — ${order.brand} ${order.model}`;
    document.getElementById("modalSubtitle").textContent = `Cliente: ${order.clientName} (${order.telephone})`;
    document.getElementById("modalBudget").value = order.budget !== null ? order.budget : "";
    document.getElementById("modalAdditionalPaid").value = "0";
    document.getElementById("modalCurrentPaidHint").textContent =
        `Abonado hasta ahora: ${formatMoney(order.amountPaid)} | Saldo actual: ${formatMoney(order.balanceDue)}`;

    paymentModal.classList.remove("hidden");
}

document.getElementById("btnCloseModal").addEventListener("click", () => {
    paymentModal.classList.add("hidden");
});

document.getElementById("paymentForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const idOrder = document.getElementById("modalOrderId").value;
    const budgetVal = document.getElementById("modalBudget").value;
    const addPaidVal = document.getElementById("modalAdditionalPaid").value;

    const payload = {
        budget: budgetVal !== "" ? Number(budgetVal) : null,
        additionalPayment: addPaidVal !== "" ? Number(addPaidVal) : 0
    };

    try {
        const res = await fetch(`${API_BASE}/orders/${idOrder}/payment`, {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (!res.ok) {
            showAlert(data.error || "No se pudo actualizar el pago.");
            paymentModal.classList.add("hidden");
            return;
        }
        paymentModal.classList.add("hidden");
        showAlert(`Pago/presupuesto actualizado en la orden #${idOrder}.`, "success");
        loadOrders();
    } catch {
        showAlert("Error de conexión al registrar el pago.");
    }
});

// Carga inicial
loadOrders();