# Sijariya Sons — Neighborhood Kirana Store & WhatsApp Business Assistant

A complete full-stack web storefront, **WhatsApp Business Assistant**, and **Counter Staff Desk** built for **Sijariya Sons** (Jawahar Ganj, Rajiv Ward, Gadarwara, Madhya Pradesh 487551 | Phone: `088394 24190`).

## Repository Structure
```text
├── index.html                      # Customer storefront + interactive WhatsApp Assistant drawer
├── admin.html                      # Counter staff desk (pending order confirmations, handoffs & audit logs)
├── css/store.css                   # Handcrafted earthy kirana UI theme
├── js/store.js                     # Storefront catalog, FAQs & WhatsApp chat simulator (API + offline fallback)
├── js/admin.js                     # Counter desk logic for approving orders & reading logs
├── images/                         # Store & product photography
├── docker-compose.yml              # Full-stack MySQL + Spring Boot + Nginx setup
├── Dockerfile.frontend             # Static frontend container
├── nginx.conf                      # Reverse proxy routing /api/ to Spring Boot
└── backend/SijariyaSons/           # Java 17 / Spring Boot 3.4.5 Maven backend
    ├── pom.xml
    ├── mvnw / mvnw.cmd
    └── src/main/java/org/ss/sijariyasons/
        ├── controller/WhatsAppController.java
        ├── service/WhatsAppAssistantService.java
        ├── model/ (FaqEntry, ChatSession, WhatsAppEnquiry, ConversationLog, Product, CustomerOrder, OrderItem)
        └── repository/
```

## Quick Start
1. **GitHub Pages / Static Preview:** Enable GitHub Pages from the `main` branch (`/` root). `index.html` and `admin.html` work out-of-the-box with built-in browser simulation even when the backend is offline.
2. **Local Spring Boot Backend:**
   ```bash
   cd backend/SijariyaSons
   ./mvnw spring-boot:run
   ```
   Starts on `http://localhost:8080` using an embedded H2 database automatically (no manual DB setup required).
3. **WhatsApp Cloud API Webhook:**
   - Verification (`GET`): `/api/whatsapp/webhook?hub.mode=subscribe&hub.verify_token=sijariya_sons_verify_2026&hub.challenge=1234`
   - Incoming Messages (`POST`): `/api/whatsapp/webhook`
