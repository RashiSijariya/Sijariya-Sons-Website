# Production go-live checklist

The application code and deployment files are included. These external steps require ownership/access to the relevant accounts and cannot be completed offline inside the project archive.

- [ ] Set strong unique database and admin passwords in `.env`.
- [ ] Deploy to a server/provider and attach a domain with HTTPS.
- [ ] Set the production `CORS_ALLOWED_ORIGINS` to the exact website origin.
- [ ] Configure Meta WhatsApp Business Cloud API app, number, access token, webhook URL and verify token.
- [ ] Configure a Gemini API key and review usage/billing limits.
- [ ] Add real product names, prices, images, categories and stock in `/admin.html`.
- [ ] Test a customer order from catalogue to admin order list; confirm stock decrement and status updates.
- [ ] Configure database backups, log retention, monitoring and a restore test.
- [ ] Add a privacy notice and customer consent process for WhatsApp messages.
- [ ] Perform security review and load testing before public launch.
