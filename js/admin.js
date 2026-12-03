const API_BASE = "http://localhost:8080/api";

document.addEventListener("DOMContentLoaded", refreshAdminData);

async function refreshAdminData() {
  let requests = [];
  let logs = [];

  try {
    const [reqRes, logRes] = await Promise.all([
      fetch(`${API_BASE}/whatsapp/requests`),
      fetch(`${API_BASE}/whatsapp/logs`)
    ]);
    if (reqRes.ok && logRes.ok) {
      requests = await reqRes.json();
      logs = await logRes.json();
    } else {
      throw new Error("Fallback to local");
    }
  } catch (e) {
    requests = JSON.parse(localStorage.getItem("ss_requests") || "[]");
    logs = JSON.parse(localStorage.getItem("ss_logs") || "[]");
  }

  renderDashboard(requests, logs);
}

function renderDashboard(requests, logs) {
  const pendingCount = requests.filter(r => r.status === "PENDING_HUMAN_CONFIRMATION").length;
  const handoffCount = logs.filter(l => l.eventType === "HANDOFF_OPEN").length;
  const optOutCount = logs.filter(l => l.eventType === "OPT_OUT").length;

  document.getElementById("kpiPending").textContent = pendingCount;
  document.getElementById("kpiHandoffs").textContent = handoffCount;
  document.getElementById("kpiLogs").textContent = logs.length;
  document.getElementById("kpiOptOut").textContent = optOutCount;

  const reqContainer = document.getElementById("requestsContainer");
  if (!requests.length) {
    reqContainer.innerHTML = `<p style="color:#666;font-size:0.9rem;">No order or booking enquiries yet. Open the storefront WhatsApp simulator to test capturing a customer order.</p>`;
  } else {
    reqContainer.innerHTML = requests.map(r => `
      <div class="req-card">
        <div class="req-top">
          <strong>${r.id} • ${r.type} (${r.phone || r.phoneNumber})</strong>
          <span class="status-badge status-${r.status}">${r.status.replace(/_/g, " ")}</span>
        </div>
        <div style="font-size:0.9rem;margin-bottom:4px;"><strong>Items:</strong> ${r.items}</div>
        <div style="font-size:0.84rem;color:#555;"><strong>Delivery/Slot:</strong> ${r.destinationOrSlot} • <small>${r.createdAt || ""}</small></div>
        ${r.status === "PENDING_HUMAN_CONFIRMATION" ? `
          <div class="req-actions">
            <button class="btn btn-primary" style="padding:6px 12px;font-size:0.8rem;" onclick="confirmRequest('${r.id}')">Confirm &amp; Send WhatsApp Bill</button>
          </div>
        ` : ""}
      </div>
    `).join("");
  }

  const logsContainer = document.getElementById("logsContainer");
  if (!logs.length) {
    logsContainer.innerHTML = `<p style="color:#666;font-size:0.9rem;">Conversation logs will appear here as customers message the assistant.</p>`;
  } else {
    logsContainer.innerHTML = logs.map(l => `
      <div class="log-entry">
        <div class="req-top">
          <strong>${l.phone || l.phoneNumber}</strong>
          <span style="font-size:0.75rem;color:#666;">${l.eventType} • ${l.time || l.timestamp || ""}</span>
        </div>
        <div style="font-size:0.85rem;"><strong>Customer:</strong> ${l.inbound || l.inboundMessage}</div>
        <div style="font-size:0.84rem;color:#214E34;margin-top:3px;"><strong>Assistant:</strong> ${l.outbound || l.outboundReply}</div>
      </div>
    `).join("");
  }
}

async function confirmRequest(id) {
  try {
    const res = await fetch(`${API_BASE}/whatsapp/requests/${id}/confirm`, { method: "POST" });
    if (res.ok) {
      refreshAdminData();
      return;
    }
  } catch (e) {}

  const requests = JSON.parse(localStorage.getItem("ss_requests") || "[]");
  const idx = requests.findIndex(r => r.id === id);
  if (idx !== -1) {
    requests[idx].status = "CONFIRMED";
    localStorage.setItem("ss_requests", JSON.stringify(requests));
  }
  refreshAdminData();
}
