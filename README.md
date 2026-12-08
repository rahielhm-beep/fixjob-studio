# FixJob — Kampala Home Services Marketplace

**FixJob** is an on-demand home services marketplace web application built specifically for **Kampala, Uganda**. Modeled after modern high-trust service platforms, it connects Kampala households with verified salon stylists, cleaners, appliance technicians, electricians, plumbers, painters, and smart security installers with transparent **UGX** pricing and local payment support.
🌐 Live Website: https://fixjob.app/website

---

## Features

- **Kampala-First Localization**
  - Sticky neighborhood selector covering **15 Kampala suburbs & divisions**: *Kololo, Naguru, Nakasero, Bugolobi, Ntinda, Bukoto, Muyenga, Kansanga, Makindye, Munyonyo, Naalya, Kira, Namugongo, Rubaga, Kawempe*.
  - All service rates formatted in **Ugandan Shillings (`UGX`)**.
  - Automatic `+256 7XX XXX XXX` Ugandan mobile number formatting and validation.
- **Complete Service Catalog (6 Categories · 25 Services)**
  1. **Salon & Spa at Home** (Women’s haircut & styling, pedicure & manicure, Swedish/deep tissue massage, bridal makeup, men’s executive grooming)
  2. **Home Cleaning & Pest Control** (1–2 bedroom deep cleaning, 3+ bedroom villa cleaning, sofa & carpet shampooing, bathroom/kitchen descaling, fumigation)
  3. **Appliance Repair & Servicing** (AC servicing & gas refill, fridge/deep freezer repair, washing machine, microwave/electric cooker, water dispenser)
  4. **Plumbers, Electricians & Carpenters** (Fault diagnosis & breaker fixes, inverter/solar/generator maintenance, leak & cistern plumbing, water tank & booster pump installation, door & wardrobe carpentry)
  5. **Home Painting & Waterproofing** (Interior room repainting, damp-proofing & roof/wall waterproofing, painting consultation & laser quote)
  6. **Smart Home & Security Installations** (CCTV installation & mobile app setup, DSTV/GOtv alignment & wall TV mounting)
- **Interactive Discovery & Service Details**
  - Live autocomplete search across services and categories.
  - Interactive 3×3 hero category & quick-pick grid, plus horizontal carousels (*Most Booked in Kampala*, *Salon & Spa for Women*, *Quick Home Repairs*).
  - Sticky category sidebar and slide-over **Service Detail Drawer** showing inclusions, exclusions, equipment used, **30-Day FixJob Service Warranty**, and Kampala customer reviews.
- **Multi-Step Booking & Checkout Flow**
  - **Cart & FixJob Plus**: Quantity steppers (`[- 1 +]`) and an interactive **FixJob Plus** toggle (`Save 15% on every booking`).
  - **Step 1 — Kampala Address**: Suburb, plot/street landmark, apartment/gate notes, and `+256` phone number.
  - **Step 2 — Date & Time Slot**: 6-day date picker and 1-hour arrival windows (`8:00 AM – 7:00 PM`).
  - **Step 3 — Payment Method**: **MTN Mobile Money (MoMo)**, **Airtel Money**, **Visa / Mastercard**, and **Pay Cash After Service**.
  - **Confirmation**: Generates a unique Booking ID (e.g., `FJ-KLA-8492`) and assigns a verified Kampala specialist profile.
- **My Bookings Dashboard & Partner Onboarding**
  - View **Upcoming** vs. **Completed & Past** bookings, reschedule time slots, cancel bookings, and submit 1–5 star reviews.
  - **Register as a Pro** application modal for Kampala technicians, stylists, and cleaners.
  - Persistent client-side state via `localStorage` across sessions.

---

## Tech Stack

- **Framework:** React 19 + TypeScript
- **Build Tool:** Vite 8
- **Styling:** Tailwind CSS v4
- **Icons:** Lucide React
- **Typography:** Plus Jakarta Sans, DM Sans, JetBrains Mono

---

## Project Structure

```text
├── index.html
├── metadata.json
├── package.json
├── vite.config.ts
└── src/
    ├── App.tsx
    ├── index.css
    ├── main.tsx
    ├── types.ts
    ├── assets/
    │   └── images/
    ├── data/
    │   └── catalog.ts
    └── components/
        ├── BookingsDashboard.tsx
        ├── CategoryCatalog.tsx
        ├── CheckoutDrawer.tsx
        ├── Header.tsx
        ├── HeroSection.tsx
        ├── HomeCarousels.tsx
        ├── MobileBottomNav.tsx
        ├── PartnerModal.tsx
        ├── ProfileModal.tsx
        ├── ServiceDetailModal.tsx
        └── ServiceImage.tsx
```

---

## Getting Started

### Prerequisites

- **Node.js** 18+ (or Bun)

### Installation & Local Development

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/fixjob-kampala.git
   cd fixjob-kampala
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Start the development server**
   ```bash
   npm run dev
   ```
   Open [http://localhost:3000](http://localhost:3000) in your browser.

### Available Scripts

| Command | Description |
| :--- | :--- |
| `npm run dev` | Starts Vite dev server on port `3000` |
| `npm run build` | Builds the production bundle into `dist/` |
| `npm run preview` | Previews the production build locally |
| `npm run lint` | Runs TypeScript type-checking (`tsc --noEmit`) |

---

## Revenue Model

FixJob is designed around a marketplace model tailored for Kampala:

1. **Service Commission (15%–20%)**: Applied per completed booking in exchange for customer acquisition, escrow/payment handling, and the 30-day warranty.
2. **FixJob Plus Membership (`UGX 25,000/month`)**: Gives households 15% off every booking and priority slots while creating recurring monthly revenue.
3. **Partner Supplies & Add-ons**: Optional wholesale consumables (cleaning agents, refrigerant, salon kits) supplied to vetted professionals.

---

## License

This project is open source under the [Apache-2.0 License](https://www.apache.org/licenses/LICENSE-2.0).
