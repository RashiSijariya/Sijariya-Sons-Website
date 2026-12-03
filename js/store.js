const API_BASE = "http://localhost:8080/api";

const STORE_PRODUCTS = [
  { id: 1, name: "MP Sharbati Wheat Atta (10 kg)", category: "Grains & Pulses", priceNum: 460, price: "₹460", unit: "10 kg Bag", img: "images/g&p.jpg", desc: "Narmada valley Sharbati wheat, freshly chakki-milled." },
  { id: 2, name: "Unpolished Toor (Arhar) Dal", category: "Grains & Pulses", priceNum: 168, price: "₹168", unit: "1 kg", img: "images/g&p.jpg", desc: "Farm-cleaned MP arhar dal without artificial polish." },
  { id: 3, name: "Basmati Tukda Daily Rice", category: "Grains & Pulses", priceNum: 74, price: "₹74", unit: "1 kg", img: "images/g&p.jpg", desc: "Aged aromatic daily rice for khichdi & everyday meals." },
  { id: 4, name: "Kachi Ghani Mustard Oil (1 L)", category: "Spices & Oils", priceNum: 155, price: "₹155", unit: "1 Litre", img: "images/o&g.jpg", desc: "Cold-pressed pungent mustard oil for tadka & pickles." },
  { id: 5, name: "Selam Haldi & Kashmiri Mirch Pack", category: "Spices & Oils", priceNum: 140, price: "₹140", unit: "250g x 2", img: "images/sandm.jpg", desc: "Pure ground turmeric and vibrant chilli powder." },
  { id: 6, name: "Assam Strong CTC Leaf Tea", category: "Tea, Dairy & Snacks", priceNum: 210, price: "₹210", unit: "500 g", img: "images/t,c&b.jpg", desc: "Rich kadak chai blend trusted by Gadarwara homes." },
  { id: 7, name: "Pure Danedar Cow Ghee (500 ml)", category: "Tea, Dairy & Snacks", priceNum: 335, price: "₹335", unit: "500 ml Jar", img: "images/o&g.jpg", desc: "Aromatic desi ghee for rotis and festive sweets." },
  { id: 8, name: "Evening Tea Biscuits & Namkeen Box", category: "Tea, Dairy & Snacks", priceNum: 185, price: "₹185", unit: "Family Pack", img: "images/s&b.jpg", desc: "Parle-G, Good Day, Haldiram’s bhujia & snacks." },
  { id: 9, name: "Monthly Home Hygiene Saver Kit", category: "Home & Personal Care", priceNum: 499, price: "₹499", unit: "6-Item Kit", img: "images/ci.jpg", desc: "Detergent (2kg), dishwash gel, floor cleaner & soaps." },
  { id: 10, name: "Daily Bath & Oral Care Combo", category: "Home & Personal Care", priceNum: 260, price: "₹260", unit: "Combo", img: "images/pc.jpg", desc: "Colgate toothpaste, Dove/Nivea soaps & shampoo." }
];

const APPROVED_FAQS = [
  { q: "What are Sijariya Sons store timings?", a: "We are open every day from 10:00 AM to 10:00 PM at Jawahar Ganj, Purani Galla Mandi, Gadarwara." },
  { q: "Do you offer home delivery in Gadarwara?", a: "Yes! Free same-day home delivery across Jawahar Ganj, Rajiv Ward, Station Road, and nearby Gadarwara colonies on orders above ₹500." },
  { q: "How does WhatsApp order confirmation work?", a: "Send your Digital Rashan Parchi or type your grocery list on WhatsApp. Our assistant logs it immediately, and our counter staff verifies stock, exact weight, and final UPI/Cash bill before dispatch." },
  { q: "Can I book a counter pickup slot to avoid waiting?", a: "Yes. Share your item list and preferred pickup time—we pack your bag in advance so you can collect it directly at the Jawahar Ganj counter." },
  { q: "How do I stop WhatsApp updates or talk to a person?", a: "Reply STOP anytime to opt out of messages, or reply STAFF / HUMAN to connect directly with our store counter." }
];

const parchiBasket = new Map();

const localState = {
  stage: "MENU",
  draftType: null,
  draftItems: "",
  draftSlotOrAddress: "",
  optedOut: false,
  handoffActive: false
};

document.addEventListener("DOMContentLoaded", () => {
  document.getElementById("parchiDate").textContent = new Date().toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });
  renderProducts("ALL");
  renderFaqs();
  setupCategoryTabs();
  renderParchi();
  appendMessage("bot", "Namaste! Welcome to Sijariya Sons, Jawahar Ganj, Gadarwara.\n\nHow can I help you today?\n1. Ask store timings, delivery or product prices\n2. Place a grocery order (or send your Digital Parchi)\n3. Book a counter pickup slot\n4. Talk to our counter staff\n\n(Reply STOP anytime to opt out)");
});

function renderProducts(category) {
  const grid = document.getElementById("productGrid");
  const filtered = category === "ALL" ? STORE_PRODUCTS : STORE_PRODUCTS.filter(p => p.category === category);
  grid.innerHTML = filtered.map(item => `
    <article class="item-card">
      <img src="${item.img}" alt="${item.name}" loading="lazy" />
      <div class="item-card-body">
        <div>
          <span class="item-cat">${item.category}</span>
          <h3>${item.name}</h3>
          <p>${item.desc}</p>
        </div>
        <div class="item-card-foot">
          <span class="item-price">${item.price} <small style="font-weight:400;color:#666">/ ${item.unit}</small></span>
          <button class="btn-add-parchi" onclick="addToParchi(${item.id})">+ Add to Parchi</button>
        </div>
      </div>
    </article>
  `).join("");
}

function filterCatalog(cat) {
  document.querySelectorAll("#categoryTabs .cat-chip").forEach(b => {
    b.classList.toggle("active", b.dataset.cat === cat);
  });
  renderProducts(cat);
  document.getElementById("parchi-shop").scrollIntoView({ behavior: "smooth" });
}

function setupCategoryTabs() {
  document.querySelectorAll("#categoryTabs .cat-chip").forEach(btn => {
    btn.addEventListener("click", () => {
      document.querySelectorAll("#categoryTabs .cat-chip").forEach(b => b.classList.remove("active"));
      btn.classList.add("active");
      renderProducts(btn.dataset.cat);
    });
  });
}

function addToParchi(productId) {
  parchiBasket.set(productId, (parchiBasket.get(productId) || 0) + 1);
  renderParchi();
}

function updateParchiQty(productId, delta) {
  const next = (parchiBasket.get(productId) || 0) + delta;
  if (next <= 0) parchiBasket.delete(productId);
  else parchiBasket.set(productId, next);
  renderParchi();
}

function clearParchi() {
  parchiBasket.clear();
  renderParchi();
}

function renderParchi() {
  const listEl = document.getElementById("parchiItemsList");
  const summaryEl = document.getElementById("parchiSummary");
  const countBadge = document.getElementById("navParchiCount");

  let totalQty = 0;
  let totalAmount = 0;
  const rows = [];

  parchiBasket.forEach((qty, id) => {
    const prod = STORE_PRODUCTS.find(p => p.id === id);
    if (!prod) return;
    totalQty += qty;
    totalAmount += prod.priceNum * qty;
    rows.push(`
      <div class="parchi-row">
        <div>
          <span class="parchi-row-title">${prod.name}</span>
          <span class="parchi-row-sub">${prod.price} × ${qty} = ₹${prod.priceNum * qty}</span>
        </div>
        <div class="qty-controls">
          <button onclick="updateParchiQty(${id}, -1)">-</button>
          <strong>${qty}</strong>
          <button onclick="updateParchiQty(${id}, 1)">+</button>
        </div>
      </div>
    `);
  });

  countBadge.textContent = totalQty;

  if (!rows.length) {
    listEl.innerHTML = `
      <div class="parchi-empty">
        <p>Your parchi is blank.</p>
        <small>Tap <strong>“+ Add to Parchi”</strong> on any staple on the left to build your list, or type directly in the WhatsApp Assistant.</small>
      </div>`;
    summaryEl.style.display = "none";
  } else {
    listEl.innerHTML = rows.join("");
    document.getElementById("parchiTotal").textContent = `₹${totalAmount}`;
    summaryEl.style.display = "block";
  }
}

function sendParchiToWhatsApp() {
  if (!parchiBasket.size) {
    toggleChatDrawer(true);
    sendQuickPrompt("I want to place a grocery order");
    return;
  }
  const itemsList = [];
  parchiBasket.forEach((qty, id) => {
    const prod = STORE_PRODUCTS.find(p => p.id === id);
    if (prod) itemsList.push(`${qty}x ${prod.name}`);
  });
  toggleChatDrawer(true);
  sendQuickPrompt(`I want to order ${itemsList.join(", ")}`);
}

function scrollToParchi() {
  document.getElementById("parchiPad").scrollIntoView({ behavior: "smooth" });
}

function renderFaqs() {
  const list = document.getElementById("faqList");
  list.innerHTML = APPROVED_FAQS.map(f => `
    <div class="faq-box">
      <h4>${f.q}</h4>
      <p>${f.a}</p>
    </div>
  `).join("");
}

function openLicenseModal() { document.getElementById("licenseModal").classList.add("open"); }
function closeLicenseModal() { document.getElementById("licenseModal").classList.remove("open"); }

function toggleChatDrawer(open) {
  const drawer = document.getElementById("chatDrawer");
  drawer.classList.toggle("open", open);
  drawer.setAttribute("aria-hidden", String(!open));
}

function sendQuickPrompt(text) {
  toggleChatDrawer(true);
  document.getElementById("chatInput").value = text;
  handleChatSubmit(new Event("submit"));
}

async function handleChatSubmit(e) {
  e.preventDefault();
  const input = document.getElementById("chatInput");
  const text = input.value.trim();
  if (!text) return;

  const phone = document.getElementById("simPhone").value.trim() || "+91 98260 44120";
  appendMessage("user", text);
  input.value = "";

  try {
    const res = await fetch(`${API_BASE}/whatsapp/simulate`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ phoneNumber: phone, message: text })
    });
    if (!res.ok) throw new Error("Backend offline");
    const data = await res.json();
    document.getElementById("sessionStageBadge").textContent = data.stage || "ACTIVE";
    appendMessage(data.systemNotice ? "system" : "bot", data.reply);
  } catch (err) {
    const sim = simulateLocally(phone, text);
    document.getElementById("sessionStageBadge").textContent = sim.stage;
    appendMessage(sim.systemNotice ? "system" : "bot", sim.reply);
  }
}

function simulateLocally(phone, raw) {
  const msg = raw.trim();
  const lower = msg.toLowerCase();

  if (lower === "stop" || lower === "unsubscribe") {
    localState.optedOut = true;
    localState.stage = "OPTED_OUT";
    saveLocalAudit(phone, msg, "Customer opted out via STOP keyword.", "OPT_OUT");
    return { stage: "OPTED_OUT", systemNotice: true, reply: "You have been opted out of Sijariya Sons WhatsApp updates. Reply START anytime to re-subscribe." };
  }
  if (localState.optedOut && lower !== "start") {
    return { stage: "OPTED_OUT", systemNotice: true, reply: "Messaging is paused because you opted out. Reply START to resume." };
  }
  if (lower === "start") {
    localState.optedOut = false;
    localState.stage = "MENU";
    return { stage: "MENU", reply: "Welcome back to Sijariya Sons! How can we help you today?" };
  }

  if (lower.includes("staff") || lower.includes("human") || lower.includes("owner") || lower.includes("agent")) {
    localState.handoffActive = true;
    localState.stage = "HUMAN_HANDOFF";
    saveLocalAudit(phone, msg, "Escalated to Jawahar Ganj counter staff.", "HANDOFF_OPEN");
    return { stage: "HUMAN_HANDOFF", systemNotice: true, reply: "Connected to our Jawahar Ganj counter desk. Automated replies are paused while a team member reviews your chat." };
  }

  if (localState.stage === "AWAITING_ITEMS") {
    localState.draftItems = msg;
    localState.stage = "AWAITING_DELIVERY_OR_SLOT";
    return {
      stage: "AWAITING_DELIVERY_OR_SLOT",
      reply: localState.draftType === "BOOKING"
        ? "Got your list. What time would you like to pick it up at our Jawahar Ganj counter today?"
        : "Got your items! Please share your Gadarwara delivery address (or type PICKUP for counter collection)."
    };
  }

  if (localState.stage === "AWAITING_DELIVERY_OR_SLOT") {
    localState.draftSlotOrAddress = msg;
    localState.stage = "AWAITING_CONFIRMATION";
    return {
      stage: "AWAITING_CONFIRMATION",
      reply: `Please confirm your ${localState.draftType === "BOOKING" ? "Pickup Booking" : "Grocery Order"}:\n• Items: ${localState.draftItems}\n• Address/Slot: ${localState.draftSlotOrAddress}\n\nReply YES to send to our staff for confirmation, or CANCEL to discard.`
    };
  }

  if (localState.stage === "AWAITING_CONFIRMATION") {
    if (lower === "yes" || lower === "confirm") {
      const reqId = "REQ-" + Math.floor(1000 + Math.random() * 9000);
      saveLocalRequest({
        id: reqId,
        phone,
        type: localState.draftType || "ORDER",
        items: localState.draftItems,
        destinationOrSlot: localState.draftSlotOrAddress,
        status: "PENDING_HUMAN_CONFIRMATION",
        createdAt: new Date().toLocaleTimeString()
      });
      localState.stage = "MENU";
      return { stage: "MENU", reply: `Request ${reqId} logged! Our counter staff at Sijariya Sons (Jawahar Ganj) will verify stock and confirm your final bill shortly.` };
    } else {
      localState.stage = "MENU";
      return { stage: "MENU", reply: "Request cancelled. How else can I assist you?" };
    }
  }

  if (lower.includes("pickup") || lower.includes("book") || lower.includes("slot")) {
    localState.draftType = "BOOKING";
    localState.stage = "AWAITING_ITEMS";
    return { stage: "AWAITING_ITEMS", reply: "Sure! Let's book a counter pickup slot. Please type the grocery items and quantities you need packed." };
  }

  if (lower.includes("order") || lower.includes("buy") || lower.includes("need") || lower.includes("kg")) {
    localState.draftType = "ORDER";
    if (lower.startsWith("i want to order ") && msg.length > 16) {
      localState.draftItems = msg.substring(16);
      localState.stage = "AWAITING_DELIVERY_OR_SLOT";
      return { stage: "AWAITING_DELIVERY_OR_SLOT", reply: `Added "${localState.draftItems}". Please share your Gadarwara delivery address or preferred pickup time.` };
    }
    localState.stage = "AWAITING_ITEMS";
    return { stage: "AWAITING_ITEMS", reply: "Happy to take your order! Please list the items and quantities (e.g., 5kg Sharbati Atta, 1kg Toor Dal, 1L Mustard Oil)." };
  }

  if (lower.includes("time") || lower.includes("timing") || lower.includes("open") || lower.includes("hour")) {
    saveLocalAudit(phone, msg, "Answered store hours FAQ", "FAQ_MATCH");
    return { stage: "MENU", reply: APPROVED_FAQS[0].a };
  }
  if (lower.includes("deliver") || lower.includes("address") || lower.includes("location") || lower.includes("where")) {
    saveLocalAudit(phone, msg, "Answered delivery & location FAQ", "FAQ_MATCH");
    return { stage: "MENU", reply: APPROVED_FAQS[1].a };
  }
  if (lower.includes("price") || lower.includes("rate") || lower.includes("atta") || lower.includes("dal") || lower.includes("oil")) {
    const match = STORE_PRODUCTS.find(p => lower.includes(p.name.toLowerCase().split(" ")[1]) || lower.includes(p.category.toLowerCase().split(" ")[0]));
    if (match) {
      return { stage: "MENU", reply: `${match.name} is currently ${match.price} (${match.unit}). ${match.desc}\n\nReply "Order ${match.name}" to add it to a request.` };
    }
    return { stage: "MENU", reply: "Popular rates today: MP Sharbati Atta ₹460/10kg, Unpolished Toor Dal ₹168/kg, Kachi Ghani Mustard Oil ₹155/L. Reply with item names to place an order!" };
  }

  saveLocalAudit(phone, msg, "Fallback menu prompt", "UNMATCHED_FALLBACK");
  return { stage: "MENU", reply: "I didn't quite catch that. You can ask about store timings, delivery, product prices, type 'Place Order', 'Book Pickup', or 'Talk to staff'." };
}

function saveLocalRequest(req) {
  const existing = JSON.parse(localStorage.getItem("ss_requests") || "[]");
  existing.unshift(req);
  localStorage.setItem("ss_requests", JSON.stringify(existing));
  saveLocalAudit(req.phone, req.items, `Captured ${req.type} (${req.id})`, "CAPTURED_REQUEST");
}

function saveLocalAudit(phone, inbound, outbound, eventType) {
  const logs = JSON.parse(localStorage.getItem("ss_logs") || "[]");
  logs.unshift({ time: new Date().toLocaleTimeString(), phone, inbound, outbound, eventType });
  localStorage.setItem("ss_logs", JSON.stringify(logs.slice(0, 50)));
}

function appendMessage(sender, text) {
  const box = document.getElementById("chatMessages");
  const div = document.createElement("div");
  div.className = `msg ${sender}`;
  const time = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  div.innerHTML = `${escapeHtml(text)}<span class="msg-time">${time}</span>`;
  box.appendChild(div);
  box.scrollTop = box.scrollHeight;
}

function resetSimulator() {
  localState.stage = "MENU";
  localState.draftItems = "";
  localState.draftSlotOrAddress = "";
  localState.handoffActive = false;
  document.getElementById("sessionStageBadge").textContent = "MENU";
  document.getElementById("chatMessages").innerHTML = "";
  appendMessage("bot", "Chat reset. Welcome to Sijariya Sons, Gadarwara! How can we help?");
}

function escapeHtml(str) {
  return str.replace(/[&<>"']/g, m => ({ '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;' }[m]));
}
