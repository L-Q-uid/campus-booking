const venueGrid = document.querySelector("#venueGrid");
const venueCount = document.querySelector("#venueCount");
const bookingDialog = document.querySelector("#bookingDialog");
const bookingsDialog = document.querySelector("#bookingsDialog");
const bookingForm = document.querySelector("#bookingForm");
const bookingList = document.querySelector("#bookingList");
const toast = document.querySelector("#toast");

async function request(url, options = {}) {
    const response = await fetch(url, {
        headers: { "Content-Type": "application/json" },
        ...options
    });
    const data = await response.json();
    if (!response.ok) {
        throw new Error(data.message || "请求失败");
    }
    return data;
}

async function loadVenues() {
    const keyword = encodeURIComponent(document.querySelector("#keywordInput").value.trim());
    const type = encodeURIComponent(document.querySelector("#typeSelect").value);
    const venues = await request(`/api/venues?keyword=${keyword}&type=${type}`);
    venueCount.textContent = `${venues.length} 个场地`;
    venueGrid.innerHTML = venues.map(venue => `
        <article class="venue-card">
            <div class="venue-type">${venue.type}</div>
            <h3>${escapeHtml(venue.name)}</h3>
            <p class="venue-location">${escapeHtml(venue.location)}</p>
            <p>${escapeHtml(venue.description)}</p>
            <div class="venue-footer">
                <span>可容纳 ${venue.capacity} 人</span>
                <button onclick="openBooking(${venue.id}, '${escapeHtml(venue.name)}')">立即预约</button>
            </div>
        </article>
    `).join("") || `<div class="empty-state">没有找到符合条件的场地</div>`;
}

function openBooking(id, name) {
    bookingForm.reset();
    document.querySelector("#venueId").value = id;
    document.querySelector("#selectedVenueName").textContent = name;
    document.querySelector("[name=bookingDate]").min = new Date().toISOString().split("T")[0];
    bookingDialog.showModal();
}

bookingForm.addEventListener("submit", async event => {
    event.preventDefault();
    const values = Object.fromEntries(new FormData(bookingForm));
    values.venueId = Number(values.venueId);
    try {
        await request("/api/bookings", { method: "POST", body: JSON.stringify(values) });
        bookingDialog.close();
        showToast("预约成功");
    } catch (error) {
        showToast(error.message, true);
    }
});

async function loadBookings() {
    const studentId = document.querySelector("#studentLookup").value.trim();
    if (!studentId) {
        showToast("请先输入学号", true);
        return;
    }
    try {
        const bookings = await request(`/api/bookings?studentId=${encodeURIComponent(studentId)}`);
        renderBookings(bookings);
    } catch (error) {
        showToast(error.message, true);
    }
}

function renderBookings(bookings) {
    if (!bookings.length) {
        bookingList.innerHTML = "暂时没有预约记录";
        bookingList.className = "booking-list empty-state";
        return;
    }
    bookingList.className = "booking-list";
    bookingList.innerHTML = bookings.map(booking => `
        <article class="booking-item">
            <div>
                <strong>${escapeHtml(booking.venueName)}</strong>
                <p>${booking.bookingDate} · ${booking.startTime} - ${booking.endTime}</p>
                <small>${escapeHtml(booking.purpose)}</small>
            </div>
            <div class="booking-actions">
                <span class="status ${booking.status.toLowerCase()}">${booking.status === "ACTIVE" ? "预约中" : "已取消"}</span>
                ${booking.status === "ACTIVE" ? `<button onclick="cancelBooking(${booking.id})">取消预约</button>` : ""}
            </div>
        </article>
    `).join("");
}

async function cancelBooking(id) {
    try {
        await request(`/api/bookings/${id}`, { method: "DELETE" });
        showToast("预约已取消");
        await loadBookings();
    } catch (error) {
        showToast(error.message, true);
    }
}

function showToast(message, isError = false) {
    toast.textContent = message;
    toast.className = `toast visible ${isError ? "error" : ""}`;
    setTimeout(() => toast.className = "toast", 2200);
}

function escapeHtml(value) {
    const element = document.createElement("div");
    element.textContent = value;
    return element.innerHTML;
}

document.querySelector("#searchButton").addEventListener("click", loadVenues);
document.querySelector("#showBookingsButton").addEventListener("click", () => bookingsDialog.showModal());
document.querySelector("#lookupButton").addEventListener("click", loadBookings);
document.querySelectorAll("[data-close]").forEach(button => {
    button.addEventListener("click", () => document.querySelector(`#${button.dataset.close}`).close());
});

loadVenues().catch(error => showToast(error.message, true));
