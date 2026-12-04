const API_SERVICES = "/api/services";
const API_APPOINTMENTS = "/api/appointments";

const CATEGORY_NAMES = { HAIRCUT: "Стрижка", BEARD: "Борода", CARE: "Догляд", COMBO: "Комплекс" };
const DEFAULT_IMAGES = { HAIRCUT: "img/haircut.jpg", BEARD: "img/beard.jpg", CARE: "img/shave.jpg", COMBO: "img/combo.jpg" };

let services = [];
let activeCategory = "ALL";
let sortMode = "default";

const gallery = document.getElementById("gallery");
const servicesTable = document.getElementById("servicesTable");
const appointmentsTable = document.getElementById("appointmentsTable");
const serviceForm = document.getElementById("serviceForm");
const bookingForm = document.getElementById("bookingForm");
const bookingService = document.getElementById("bookingService");

async function request(url, options = {}) {
    const response = await fetch(url, {
        headers: { "Content-Type": "application/json" },
        ...options
    });
    if (!response.ok) {
        let message = `Помилка ${response.status}`;
        try {
            const body = await response.json();
            if (body.message) message = body.message;
        } catch (e) { /* відповідь без тіла */ }
        throw new Error(message);
    }
    return response.status === 204 ? null : response.json();
}

async function loadServices() {
    try {
        services = await request(API_SERVICES);
        renderGallery();
        renderServicesTable();
        renderServiceOptions();
    } catch (e) {
        gallery.innerHTML = `<p class="form__message--error">Не вдалося завантажити послуги: ${e.message}</p>`;
    }
}

async function loadAppointments() {
    try {
        const appointments = await request(API_APPOINTMENTS);
        appointmentsTable.innerHTML = appointments.length
            ? appointments.map(a => `
                <tr>
                    <td>${formatDate(a.startTime)}</td>
                    <td>${escapeHtml(a.clientName)}</td>
                    <td>${escapeHtml(a.phone)}</td>
                    <td>${escapeHtml(a.serviceName)}</td>
                    <td>${escapeHtml(a.barberName || "—")}</td>
                </tr>`).join("")
            : `<tr><td colspan="5" class="muted">Записів поки немає</td></tr>`;
    } catch (e) {
        appointmentsTable.innerHTML = `<tr><td colspan="5" class="form__message--error">${e.message}</td></tr>`;
    }
}

function visibleServices() {
    const list = services.filter(s => activeCategory === "ALL" || s.category === activeCategory);
    if (sortMode === "priceAsc") list.sort((a, b) => a.price - b.price);
    if (sortMode === "priceDesc") list.sort((a, b) => b.price - a.price);
    if (sortMode === "rating") list.sort((a, b) => (b.rating || 0) - (a.rating || 0));
    return list;
}

function renderGallery() {
    const list = visibleServices();
    if (!list.length) {
        gallery.innerHTML = `<p class="muted">У цій категорії поки немає послуг.</p>`;
        return;
    }
    gallery.innerHTML = list.map(s => `
        <article class="service-card">
            <img class="service-card__img" src="${escapeHtml(s.imageUrl || DEFAULT_IMAGES[s.category] || "img/default.svg")}"
                 alt="${escapeHtml(s.name)}" onerror="this.src='img/default.svg'">
            <div class="service-card__body">
                <span class="service-card__meta">${s.durationMin} хв · ★ ${Number(s.rating || 0).toFixed(1)} · ${CATEGORY_NAMES[s.category] || s.category}</span>
                <h3>${escapeHtml(s.name)}</h3>
                <p>${escapeHtml(s.description || "")}</p>
                <div class="service-card__bottom">
                    <span class="price">${formatPrice(s.price)} грн</span>
                    <button class="link" onclick="bookService(${s.id})">Записатись →</button>
                </div>
            </div>
        </article>`).join("");
}

function renderServicesTable() {
    servicesTable.innerHTML = services.map(s => `
        <tr>
            <td>${s.id}</td>
            <td>${escapeHtml(s.name)}</td>
            <td>${CATEGORY_NAMES[s.category] || s.category}</td>
            <td>${s.durationMin}</td>
            <td>${formatPrice(s.price)} грн</td>
            <td class="actions">
                <button class="icon-btn" onclick="startEdit(${s.id})">Редагувати</button>
                <button class="icon-btn icon-btn--danger" onclick="deleteService(${s.id})">Видалити</button>
            </td>
        </tr>`).join("");
}

function renderServiceOptions() {
    bookingService.innerHTML = services
        .map(s => `<option value="${s.id}">${escapeHtml(s.name)} — ${formatPrice(s.price)} грн</option>`)
        .join("");
}

function bookService(id) {
    bookingService.value = id;
    document.getElementById("booking").scrollIntoView();
}

function bookBarber(name) {
    document.getElementById("bookingBarber").value = name;
    document.getElementById("booking").scrollIntoView();
}

function startEdit(id) {
    const s = services.find(item => item.id === id);
    if (!s) return;
    for (const field of ["id", "name", "category", "durationMin", "price", "rating", "description", "imageUrl"]) {
        serviceForm.elements[field].value = s[field] ?? "";
    }
    document.getElementById("serviceFormTitle").textContent = `Редагування послуги #${id}`;
    document.getElementById("cancelEdit").hidden = false;
    serviceForm.scrollIntoView({ block: "center" });
}

function resetServiceForm() {
    serviceForm.reset();
    serviceForm.elements.id.value = "";
    document.getElementById("serviceFormTitle").textContent = "Нова послуга";
    document.getElementById("cancelEdit").hidden = true;
}

async function deleteService(id) {
    if (!confirm("Видалити цю послугу?")) return;
    try {
        await request(`${API_SERVICES}/${id}`, { method: "DELETE" });
        showMessage("serviceMessage", "Послугу видалено", true);
        await loadServices();
    } catch (e) {
        showMessage("serviceMessage", e.message, false);
    }
}

serviceForm.addEventListener("submit", async event => {
    event.preventDefault();
    const data = new FormData(serviceForm);
    const id = data.get("id");
    const service = {
        name: data.get("name").trim(),
        category: data.get("category"),
        durationMin: Number(data.get("durationMin")),
        price: Number(data.get("price")),
        rating: data.get("rating") ? Number(data.get("rating")) : null,
        description: data.get("description").trim(),
        imageUrl: data.get("imageUrl").trim() || DEFAULT_IMAGES[data.get("category")]
    };
    try {
        if (id) {
            await request(`${API_SERVICES}/${id}`, { method: "PUT", body: JSON.stringify(service) });
            showMessage("serviceMessage", "Зміни збережено", true);
        } else {
            await request(API_SERVICES, { method: "POST", body: JSON.stringify(service) });
            showMessage("serviceMessage", "Послугу додано", true);
        }
        resetServiceForm();
        await loadServices();
    } catch (e) {
        showMessage("serviceMessage", e.message, false);
    }
});

bookingForm.addEventListener("submit", async event => {
    event.preventDefault();
    const data = new FormData(bookingForm);
    const appointment = {
        clientName: data.get("clientName").trim(),
        phone: data.get("phone").trim(),
        barberName: data.get("barberName"),
        serviceId: Number(data.get("serviceId")),
        startTime: data.get("startTime")
    };
    try {
        await request(API_APPOINTMENTS, { method: "POST", body: JSON.stringify(appointment) });
        showMessage("bookingMessage", `Дякуємо, ${appointment.clientName}! Запис на ${formatDate(appointment.startTime)} підтверджено.`, true);
        bookingForm.reset();
        await loadAppointments();
    } catch (e) {
        showMessage("bookingMessage", e.message, false);
    }
});

document.getElementById("cancelEdit").addEventListener("click", resetServiceForm);

document.getElementById("categoryFilter").addEventListener("click", event => {
    const chip = event.target.closest(".chip");
    if (!chip) return;
    document.querySelectorAll(".chip").forEach(c => c.classList.toggle("chip--active", c === chip));
    activeCategory = chip.dataset.category;
    renderGallery();
});

document.getElementById("sortSelect").addEventListener("change", event => {
    sortMode = event.target.value;
    renderGallery();
});

function showMessage(elementId, text, ok) {
    const el = document.getElementById(elementId);
    el.textContent = text;
    el.className = "form__message " + (ok ? "form__message--ok" : "form__message--error");
}

function formatPrice(value) {
    return Number(value).toLocaleString("uk-UA", { maximumFractionDigits: 2 });
}

function formatDate(value) {
    return new Date(value).toLocaleString("uk-UA", { day: "2-digit", month: "2-digit", hour: "2-digit", minute: "2-digit" });
}

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

function setMinBookingTime() {
    const min = new Date(Date.now() + 60 * 60 * 1000);
    min.setMinutes(Math.ceil(min.getMinutes() / 15) * 15, 0, 0);
    const local = new Date(min.getTime() - min.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
    bookingForm.elements.startTime.min = local;
}

setMinBookingTime();
loadServices();
loadAppointments();
