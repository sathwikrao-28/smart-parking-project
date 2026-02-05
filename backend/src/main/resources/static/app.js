const API_BASE = "";

function api(path, options = {}) {
  const opts = {
    headers: { "Content-Type": "application/json" },
    ...options
  };
  return fetch(API_BASE + path, opts).then(async (res) => {
    if (!res.ok) {
      const text = await res.text();
      throw new Error(text || `Request failed: ${res.status}`);
    }
    if (res.status === 204) return null;
    return res.json();
  });
}

function setUser(user) {
  localStorage.setItem("sp_user", JSON.stringify(user));
}

function getUser() {
  const raw = localStorage.getItem("sp_user");
  return raw ? JSON.parse(raw) : null;
}

function setAdmin(admin) {
  localStorage.setItem("sp_admin", JSON.stringify(admin));
}

function getAdmin() {
  const raw = localStorage.getItem("sp_admin");
  return raw ? JSON.parse(raw) : null;
}

function uiInitUser() {
  loadLots();
  loadBookings();
}

function uiInitAdmin() {
  adminLoadLots();
  adminLoadBookings();
  adminRevenue();
}

function loginUser() {
  const email = document.getElementById("loginEmail").value;
  const password = document.getElementById("loginPassword").value;
  api("/login", {
    method: "POST",
    body: JSON.stringify({ email, password })
  })
    .then((user) => {
      setUser(user);
      alert("Login successful.");
      location.href = "user.html";
    })
    .catch(() => alert("Invalid login."));
}

function registerUser() {
  const name = document.getElementById("regName").value;
  const email = document.getElementById("regEmail").value;
  const password = document.getElementById("regPassword").value;
  api("/register", {
    method: "POST",
    body: JSON.stringify({ name, email, password })
  })
    .then((user) => {
      setUser(user);
      alert("Account created. You can start booking.");
      location.href = "user.html";
    })
    .catch(() => alert("Registration failed. Email may already exist."));
}

function loginAdmin() {
  const email = document.getElementById("adminEmail").value;
  const password = document.getElementById("adminPassword").value;
  api("/admin/login", {
    method: "POST",
    body: JSON.stringify({ email, password })
  })
    .then((admin) => {
      setAdmin(admin);
      alert("Admin login successful.");
      location.href = "admin.html";
    })
    .catch(() => alert("Invalid admin login."));
}

function loadLots() {
  const table = document.getElementById("lotsTable");
  if (!table) return;
  api("/lots")
    .then((lots) => {
      table.innerHTML = lots
        .map(
          (l) => `
      <tr>
        <td>${l.id}</td>
        <td>${l.name}</td>
        <td>${l.location}</td>
        <td>${l.totalSlots2W}</td>
        <td>${l.availableSlots2W}</td>
        <td>${l.pricePerHour2W}</td>
        <td>${l.totalSlots4W}</td>
        <td>${l.availableSlots4W}</td>
        <td>${l.pricePerHour4W}</td>
      </tr>
    `
        )
        .join("");
    })
    .catch(() => {
      table.innerHTML = "<tr><td colspan='9'>Failed to load lots.</td></tr>";
    });
}

function loadBookings() {
  const list = document.getElementById("bookingList");
  if (!list) return;
  const user = getUser();
  if (!user) {
    list.innerHTML = "<tr><td colspan='9'>Login to see bookings.</td></tr>";
    return;
  }
  api(`/bookings?userId=${user.id}`)
    .then((bookings) => {
      if (!bookings.length) {
        list.innerHTML = "<tr><td colspan='9'>No active bookings.</td></tr>";
        return;
      }
      list.innerHTML = bookings
        .map(
          (b) => `
      <tr>
        <td>${b.id}</td>
        <td>${b.vehicleNumber}</td>
        <td>${b.vehicleType}</td>
        <td>${new Date(b.startTime).toLocaleString()}</td>
        <td>${new Date(b.endTime).toLocaleString()}</td>
        <td>${b.amountPaid}</td>
        <td>${b.totalAmount}</td>
        <td>${b.fineAmount}</td>
        <td class="actions">
          <button class="danger" onclick="cancelBooking(${b.id})">Cancel</button>
          <button class="secondary" onclick="extendBooking(${b.id})">Extend</button>
          <button onclick="exitBooking(${b.id})">Exit</button>
        </td>
      </tr>
    `
        )
        .join("");
    })
    .catch(() => {
      list.innerHTML = "<tr><td colspan='9'>Failed to load bookings.</td></tr>";
    });
}

function bookSlot() {
  const user = getUser();
  if (!user) {
    alert("Please login first.");
    return;
  }
  const lotId = Number(document.getElementById("lotId").value);
  const vehicleNumber = document.getElementById("vehicleNumber").value;
  const vehicleType = document.getElementById("vehicleType").value;
  const hours = Number(document.getElementById("hours").value || 1);

  api("/book", {
    method: "POST",
    body: JSON.stringify({ userId: user.id, lotId, vehicleNumber, vehicleType, hours })
  })
    .then((resp) => {
      alert(`Booked. Advance paid: ₹${resp.amountPaid}`);
      loadLots();
      loadBookings();
    })
    .catch((err) => alert(`Booking failed: ${err.message}`));
}

function cancelBooking(id) {
  const user = getUser();
  api("/cancel", {
    method: "POST",
    body: JSON.stringify({ bookingId: id, userId: user ? user.id : null })
  })
    .then((resp) => {
      alert(`Cancelled. Fee: ₹${resp.cancellationFee}`);
      loadLots();
      loadBookings();
    })
    .catch((err) => alert(`Cancel failed: ${err.message}`));
}

function extendBooking(id) {
  api("/extend", {
    method: "POST",
    body: JSON.stringify({ bookingId: id, extraMinutes: 30 })
  })
    .then((resp) => {
      alert(`Extended. Added cost: ₹${resp.amountDue}`);
      loadBookings();
    })
    .catch((err) => alert(`Extend failed: ${err.message}`));
}

function exitBooking(id) {
  api("/exit", {
    method: "POST",
    body: JSON.stringify({ bookingId: id })
  })
    .then((resp) => {
      alert(`Exit complete. Amount due: ₹${resp.amountDue}`);
      loadLots();
      loadBookings();
    })
    .catch((err) => alert(`Exit failed: ${err.message}`));
}

function adminLoadLots() {
  const table = document.getElementById("adminLotsTable");
  if (!table) return;
  api("/admin/lots")
    .then((lots) => {
      const revLots = document.getElementById("revLots");
      if (revLots) revLots.innerText = lots.length;
      table.innerHTML = lots
        .map(
          (l) => `
      <tr>
        <td>${l.id}</td>
        <td>${l.name}</td>
        <td>${l.location}</td>
        <td>${l.totalSlots2W}</td>
        <td>${l.totalSlots4W}</td>
        <td>${l.availableSlots2W}</td>
        <td>${l.availableSlots4W}</td>
        <td>${l.pricePerHour2W}</td>
        <td>${l.pricePerHour4W}</td>
        <td class="actions"><button class="danger" onclick="deleteLot(${l.id})">Remove</button></td>
      </tr>
    `
        )
        .join("");
    })
    .catch(() => {
      table.innerHTML = "<tr><td colspan='10'>Failed to load lots.</td></tr>";
    });
}

function saveLot() {
  const lotId = document.getElementById("lotIdAdmin").value;
  const name = document.getElementById("lotNameAdmin").value;
  const location = document.getElementById("lotLocationAdmin").value;
  const totalSlots2W = Number(document.getElementById("total2W").value);
  const totalSlots4W = Number(document.getElementById("total4W").value);
  const pricePerHour2W = Number(document.getElementById("price2W").value);
  const pricePerHour4W = Number(document.getElementById("price4W").value);

  const payload = { name, location, totalSlots2W, totalSlots4W, pricePerHour2W, pricePerHour4W };
  const method = lotId ? "PUT" : "POST";
  const url = lotId ? `/admin/lots/${lotId}` : "/admin/lots";

  api(url, { method, body: JSON.stringify(payload) })
    .then(() => {
      alert("Lot saved.");
      adminLoadLots();
    })
    .catch((err) => alert(`Save failed: ${err.message}`));
}

function deleteLot(id) {
  api(`/admin/lots/${id}`, { method: "DELETE" })
    .then(() => {
      alert("Lot removed.");
      adminLoadLots();
    })
    .catch((err) => alert(`Delete failed: ${err.message}`));
}

function adminLoadBookings() {
  const table = document.getElementById("adminBookingsTable");
  if (!table) return;
  api("/admin/bookings")
    .then((bookings) => {
      if (!bookings.length) {
        table.innerHTML = "<tr><td colspan='9'>No bookings yet.</td></tr>";
        return;
      }
      table.innerHTML = bookings
        .map(
          (b) => `
      <tr>
        <td>${b.id}</td>
        <td>${b.userId}</td>
        <td>${b.vehicleNumber}</td>
        <td>${b.vehicleType}</td>
        <td>${b.status}</td>
        <td>${b.amountPaid}</td>
        <td>${b.fineAmount}</td>
        <td>${b.cancellationFee}</td>
        <td class="actions"><button class="danger" onclick="adminCancel(${b.id})">Cancel</button></td>
      </tr>
    `
        )
        .join("");
    })
    .catch(() => {
      table.innerHTML = "<tr><td colspan='9'>Failed to load bookings.</td></tr>";
    });
}

function adminCancel(id) {
  api(`/admin/bookings/${id}/cancel`, { method: "POST" })
    .then((resp) => {
      alert(`Booking cancelled. Fee: ₹${resp.cancellationFee}`);
      adminLoadBookings();
      adminRevenue();
      adminLoadLots();
    })
    .catch((err) => alert(`Cancel failed: ${err.message}`));
}

function adminRevenue() {
  api("/admin/revenue")
    .then((data) => {
      const el = document.getElementById("revenueValue");
      if (el) el.innerText = data.totalRevenue.toFixed(2);
      const today = document.getElementById("revToday");
      const week = document.getElementById("revWeek");
      if (today) today.innerText = `₹${data.totalRevenue.toFixed(0)}`;
      if (week) week.innerText = `₹${data.totalRevenue.toFixed(0)}`;
    })
    .catch(() => {});
}

function mockRefresh() {
  loadLots();
  loadBookings();
}
