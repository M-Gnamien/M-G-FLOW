(() => {
  "use strict";

  const STORAGE_KEY = "mg_flow_pwa_data_v1";
  const SHIFTS = ["Matin", "Après-midi", "Nuit"];
  const TEAMS = ["Équipe Alpha", "Équipe Bêta", "Équipe Gamma"];
  const ROLES = [
    "Chef de ligne",
    "Opérateur machine",
    "Contrôleur qualité",
    "Technicien maintenance",
    "Magasinier"
  ];
  const STOCK_CATEGORIES = ["Matière première", "Emballage", "Additif", "Consommable"];
  const STOCK_UNITS = ["kg", "L", "unités", "sacs", "rouleaux", "cartons"];
  const INCIDENT_CATEGORIES = ["Panne machine", "Qualité", "Énergie / Réseau", "Sécurité"];
  const INCIDENT_SEVERITIES = ["Faible", "Moyenne", "Critique"];
  const INCIDENT_STATUSES = ["Ouvert", "En cours", "Résolu"];
  const COMMON_PRODUCTS = [
    "Huile de Palme Raffinée 1L",
    "Savon Ménager 400g",
    "Bouteilles Eau Minérale 1.5L",
    "Farine de Manioc 5kg",
    "Jus de Bissap 50cl"
  ];

  // Utilitaires sécurité & formatage
  function esc(value) {
    return String(value ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function todayIso() {
    return offsetDaysIso(0);
  }

  function offsetDaysIso(offset) {
    const d = new Date();
    d.setDate(d.getDate() + offset);
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return `${y}-${m}-${day}`;
  }

  function parseIso(iso) {
    if (!/^\d{4}-\d{2}-\d{2}$/.test(iso || "")) return null;
    const [y, m, d] = iso.split("-").map(Number);
    const dt = new Date(y, m - 1, d);
    return Number.isNaN(dt.getTime()) ? null : dt;
  }

  function fmtDateShort(iso) {
    const dt = parseIso(iso);
    if (!dt) return esc(iso);
    return new Intl.DateTimeFormat("fr-FR", { day: "2-digit", month: "short", year: "numeric" }).format(dt);
  }

  function fmtDateFull(iso) {
    const dt = parseIso(iso);
    if (!dt) return esc(iso);
    const s = new Intl.DateTimeFormat("fr-FR", { weekday: "long", day: "numeric", month: "long", year: "numeric" }).format(dt);
    return s.charAt(0).toUpperCase() + s.slice(1);
  }

  function fmtWeekday(iso) {
    const dt = parseIso(iso);
    if (!dt) return iso;
    const s = new Intl.DateTimeFormat("fr-FR", { weekday: "short" }).format(dt).replace(".", "");
    return s.charAt(0).toUpperCase() + s.slice(1, 3);
  }

  function fmtInt(n) {
    return new Intl.NumberFormat("fr-FR").format(Math.round(Number(n) || 0));
  }

  function fmtQty(n) {
    const num = Number(n) || 0;
    return Number.isInteger(num)
      ? fmtInt(num)
      : new Intl.NumberFormat("fr-FR", { minimumFractionDigits: 1, maximumFractionDigits: 1 }).format(num);
  }

  function pct(part, total) {
    if (!total || total <= 0) return 0;
    return (part / total) * 100;
  }

  function fmtPct(v) {
    return `${new Intl.NumberFormat("fr-FR", { minimumFractionDigits: 1, maximumFractionDigits: 1 }).format(v)}%`;
  }

  function fmtDuration(min) {
    const m = Number(min) || 0;
    if (m <= 0) return "0 min";
    if (m < 60) return `${m} min`;
    const h = Math.floor(m / 60);
    const r = m % 60;
    return r === 0 ? `${h} h` : `${h} h ${r} min`;
  }

  function nextId(list) {
    return list.reduce((max, item) => Math.max(max, Number(item.id) || 0), 0) + 1;
  }

  // Données de démonstration
  function seedData() {
    return {
      productions: [
        { id: 1, productName: "Huile de Palme Raffinée 1L", batchCode: "LOT-HP-201", dateIso: offsetDaysIso(0), shift: "Matin", teamName: "Équipe Alpha", producedQty: 1250, acceptedQty: 1218, rejectedQty: 32, notes: "Cadence optimale sur ligne de raffinage 1." },
        { id: 2, productName: "Savon Ménager 400g", batchCode: "LOT-SM-114", dateIso: offsetDaysIso(0), shift: "Après-midi", teamName: "Équipe Bêta", producedQty: 980, acceptedQty: 945, rejectedQty: 35, notes: "Légère variation de coupe sur moule n°3." },
        { id: 3, productName: "Bouteilles Eau Minérale 1.5L", batchCode: "LOT-EM-309", dateIso: offsetDaysIso(-1), shift: "Matin", teamName: "Équipe Alpha", producedQty: 1800, acceptedQty: 1762, rejectedQty: 38, notes: "Contrôle qualité validé sans alerte." },
        { id: 4, productName: "Jus de Bissap 50cl", batchCode: "LOT-JB-087", dateIso: offsetDaysIso(-1), shift: "Après-midi", teamName: "Équipe Bêta", producedQty: 1120, acceptedQty: 1074, rejectedQty: 46, notes: "Pasteurisation conforme, 46 bouchons défectueux." },
        { id: 5, productName: "Farine de Manioc 5kg", batchCode: "LOT-FM-402", dateIso: offsetDaysIso(-2), shift: "Matin", teamName: "Équipe Gamma", producedQty: 860, acceptedQty: 838, rejectedQty: 22, notes: "Taux d'humidité contrôlé à 11,4%." },
        { id: 6, productName: "Huile de Palme Raffinée 1L", batchCode: "LOT-HP-198", dateIso: offsetDaysIso(-2), shift: "Nuit", teamName: "Équipe Gamma", producedQty: 940, acceptedQty: 889, rejectedQty: 51, notes: "Ralentissement dû à une baisse de tension." },
        { id: 7, productName: "Savon Ménager 400g", batchCode: "LOT-SM-109", dateIso: offsetDaysIso(-3), shift: "Matin", teamName: "Équipe Alpha", producedQty: 1320, acceptedQty: 1291, rejectedQty: 29, notes: "Excellente régularité de séchage." },
        { id: 8, productName: "Bouteilles Eau Minérale 1.5L", batchCode: "LOT-EM-301", dateIso: offsetDaysIso(-4), shift: "Après-midi", teamName: "Équipe Bêta", producedQty: 1640, acceptedQty: 1582, rejectedQty: 58, notes: "Ajustement étiqueteuse effectué à 15h30." },
        { id: 9, productName: "Jus de Bissap 50cl", batchCode: "LOT-JB-081", dateIso: offsetDaysIso(-5), shift: "Matin", teamName: "Équipe Alpha", producedQty: 1090, acceptedQty: 1066, rejectedQty: 24, notes: "Lot destiné à la distribution Abidjan Sud." },
        { id: 10, productName: "Farine de Manioc 5kg", batchCode: "LOT-FM-395", dateIso: offsetDaysIso(-6), shift: "Nuit", teamName: "Équipe Gamma", producedQty: 780, acceptedQty: 742, rejectedQty: 38, notes: "Maintenance préventive du tamis après poste." },
        { id: 11, productName: "Huile de Palme Raffinée 1L", batchCode: "LOT-HP-184", dateIso: offsetDaysIso(-10), shift: "Matin", teamName: "Équipe Alpha", producedQty: 1480, acceptedQty: 1445, rejectedQty: 35, notes: "Production mensuelle haute cadence." },
        { id: 12, productName: "Savon Ménager 400g", batchCode: "LOT-SM-096", dateIso: offsetDaysIso(-14), shift: "Après-midi", teamName: "Équipe Bêta", producedQty: 1150, acceptedQty: 1104, rejectedQty: 46, notes: "Vérification lot soude caustique effectuée." }
      ],
      employees: [
        { id: 1, fullName: "Kouassi Jean-Baptiste", role: "Chef de ligne", shift: "Matin", teamName: "Équipe Alpha", phone: "+225 07 45 12 88", isActive: true, targetUnits: 1500 },
        { id: 2, fullName: "Aminata Diallo", role: "Contrôleur qualité", shift: "Matin", teamName: "Équipe Alpha", phone: "+221 77 321 44 10", isActive: true, targetUnits: 1400 },
        { id: 3, fullName: "Ousmane Traoré", role: "Opérateur machine", shift: "Matin", teamName: "Équipe Alpha", phone: "+223 76 90 12 34", isActive: true, targetUnits: 1200 },
        { id: 4, fullName: "Fatou Ndiaye", role: "Chef de ligne", shift: "Après-midi", teamName: "Équipe Bêta", phone: "+221 78 514 23 09", isActive: true, targetUnits: 1300 },
        { id: 5, fullName: "Moussa Koné", role: "Technicien maintenance", shift: "Après-midi", teamName: "Équipe Bêta", phone: "+225 05 88 31 02", isActive: true, targetUnits: 1100 },
        { id: 6, fullName: "Chantal Mensah", role: "Opérateur machine", shift: "Après-midi", teamName: "Équipe Bêta", phone: "+228 90 42 11 75", isActive: true, targetUnits: 1100 },
        { id: 7, fullName: "Ibrahim Sow", role: "Chef de ligne", shift: "Nuit", teamName: "Équipe Gamma", phone: "+224 622 45 78 19", isActive: true, targetUnits: 1000 },
        { id: 8, fullName: "Aïssata Bah", role: "Magasinier", shift: "Nuit", teamName: "Équipe Gamma", phone: "+226 70 19 88 43", isActive: true, targetUnits: 950 },
        { id: 9, fullName: "Samuel Koffi", role: "Opérateur machine", shift: "Nuit", teamName: "Équipe Gamma", phone: "+225 01 44 67 21", isActive: false, targetUnits: 900 }
      ],
      stockItems: [
        { id: 1, name: "Huile de palme brute", category: "Matière première", unit: "L", availableQty: 2450, minThreshold: 800, supplier: "AgroPalm Côte d'Ivoire" },
        { id: 2, name: "Soude caustique (perles)", category: "Additif", unit: "kg", availableQty: 140, minThreshold: 200, supplier: "Chimie Afrique SARL" },
        { id: 3, name: "Préformes PET 1.5L", category: "Emballage", unit: "unités", availableQty: 6800, minThreshold: 2500, supplier: "PlastIndus Dakar" },
        { id: 4, name: "Cartons d'emballage 12x", category: "Emballage", unit: "cartons", availableQty: 185, minThreshold: 250, supplier: "Cartonnerie de l'Ouest" },
        { id: 5, name: "Sucre cristallisé", category: "Matière première", unit: "sacs", availableQty: 64, minThreshold: 25, supplier: "Sucrivoire Négoce" },
        { id: 6, name: "Étiquettes adhésives M-G", category: "Consommable", unit: "rouleaux", availableQty: 42, minThreshold: 20, supplier: "ImpriTech Abidjan" },
        { id: 7, name: "Fleurs de Bissap séchées", category: "Matière première", unit: "kg", availableQty: 310, minThreshold: 150, supplier: "Coopérative Kédougou" }
      ],
      stockMovements: [
        { id: 1, stockItemId: 1, stockItemName: "Huile de palme brute", type: "ENTREE", quantity: 1200, unit: "L", dateIso: offsetDaysIso(0), reason: "Livraison citerne fournisseur" },
        { id: 2, stockItemId: 1, stockItemName: "Huile de palme brute", type: "SORTIE", quantity: 450, unit: "L", dateIso: offsetDaysIso(0), reason: "Consommation ligne raffinage 1" },
        { id: 3, stockItemId: 2, stockItemName: "Soude caustique (perles)", type: "SORTIE", quantity: 85, unit: "kg", dateIso: offsetDaysIso(-1), reason: "Fabrication Savon LOT-SM-114" },
        { id: 4, stockItemId: 3, stockItemName: "Préformes PET 1.5L", type: "ENTREE", quantity: 4000, unit: "unités", dateIso: offsetDaysIso(-2), reason: "Réapprovisionnement mensuel" },
        { id: 5, stockItemId: 4, stockItemName: "Cartons d'emballage 12x", type: "SORTIE", quantity: 120, unit: "cartons", dateIso: offsetDaysIso(-3), reason: "Conditionnement commande grossiste" }
      ],
      incidents: [
        { id: 1, title: "Surchauffe moteur extrudeuse", machineName: "Extrudeuse E-200", category: "Panne machine", severity: "Critique", status: "Ouvert", dateIso: offsetDaysIso(0), downtimeMinutes: 45, description: "Température palier supérieure à 85°C. Arrêt de sécurité déclenché en attendant le remplacement du ventilateur." },
        { id: 2, title: "Désalignement étiqueteuse", machineName: "Étiqueteuse Ligne A", category: "Qualité", severity: "Moyenne", status: "En cours", dateIso: offsetDaysIso(-1), downtimeMinutes: 25, description: "Décalage de 4 mm constaté sur les bouteilles 1.5L. Réglage optique du capteur en cours." },
        { id: 3, title: "Micro-coupure réseau électrique", machineName: "Tableau général TGBT", category: "Énergie / Réseau", severity: "Moyenne", status: "Résolu", dateIso: offsetDaysIso(-2), downtimeMinutes: 18, description: "Bascule automatique sur le groupe électrogène G-1. Redémarrage complet des lignes sans perte matière." },
        { id: 4, title: "Fuite légère vanne de dosage", machineName: "Doseuse D-04", category: "Panne machine", severity: "Faible", status: "Résolu", dateIso: offsetDaysIso(-4), downtimeMinutes: 15, description: "Joint torique remplacé par l'équipe de maintenance de l'après-midi." }
      ]
    };
  }

  function loadData() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (parsed && Array.isArray(parsed.productions) && Array.isArray(parsed.employees)) {
          return parsed;
        }
      }
    } catch (_) {
      // fallback seed
    }
    const seeded = seedData();
    saveData(seeded);
    return seeded;
  }

  function saveData(d) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(d));
  }

  // État global
  let data = loadData();
  let activeTab = "dashboard";
  let prodShiftFilter = "Tous";
  let prodQuery = "";
  let teamsTab = 0;
  let empShiftFilter = "Tous";
  let stockTab = 0;
  let incidentStatusFilter = "Tous";
  let reportPeriod = "WEEKLY";
  let reportOffset = 0;
  let deferredPrompt = null;
  let toastTimer = null;

  const isStandalone = () =>
    window.matchMedia("(display-mode: standalone)").matches || window.navigator.standalone === true;

  // Service Worker + beforeinstallprompt
  if ("serviceWorker" in navigator) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    });
  }

  window.addEventListener("beforeinstallprompt", (e) => {
    e.preventDefault();
    deferredPrompt = e;
    render();
  });

  window.addEventListener("appinstalled", () => {
    deferredPrompt = null;
    showToast("M-G FLOW a été installée sur votre écran d'accueil.");
    render();
  });

  function showToast(msg) {
    const el = document.getElementById("toast-root");
    el.textContent = msg;
    el.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.add("hidden"), 2800);
  }

  function closeModal() {
    const modal = document.getElementById("modal-root");
    modal.classList.add("hidden");
    modal.innerHTML = "";
  }

  function openModal(html, onBind) {
    const modal = document.getElementById("modal-root");
    modal.innerHTML = `<div class="modal-sheet">${html}</div>`;
    modal.classList.remove("hidden");
    modal.onclick = (e) => { if (e.target === modal) closeModal(); };
    if (onBind) onBind(modal.querySelector(".modal-sheet"));
  }

  // Calculs partagés
  function getTotals(list) {
    const produced = list.reduce((s, r) => s + (Number(r.producedQty) || 0), 0);
    const accepted = list.reduce((s, r) => s + (Number(r.acceptedQty) || 0), 0);
    const rejected = list.reduce((s, r) => s + (Number(r.rejectedQty) || 0), 0);
    return { produced, accepted, rejected, rate: pct(accepted, produced), rejRate: pct(rejected, produced) };
  }

  function buildWeeklySeries() {
    const days = [];
    for (let i = 6; i >= 0; i--) {
      const iso = offsetDaysIso(-i);
      const items = data.productions.filter((p) => p.dateIso === iso);
      const t = getTotals(items);
      days.push({ dateIso: iso, shortLabel: fmtWeekday(iso), fullLabel: fmtDateShort(iso), ...t });
    }
    return days;
  }

  function buildReport() {
    let startIso, endIso, title;
    if (reportPeriod === "DAILY") {
      startIso = endIso = offsetDaysIso(reportOffset);
      title = fmtDateFull(startIso);
    } else if (reportPeriod === "WEEKLY") {
      const d = new Date();
      const day = d.getDay();
      const diffToMon = (day === 0 ? -6 : 1 - day) + reportOffset * 7;
      const mon = new Date(d);
      mon.setDate(d.getDate() + diffToMon);
      const sun = new Date(mon);
      sun.setDate(mon.getDate() + 6);
      const fmt = (dt) => `${dt.getFullYear()}-${String(dt.getMonth()+1).padStart(2,"0")}-${String(dt.getDate()).padStart(2,"0")}`;
      startIso = fmt(mon);
      endIso = fmt(sun);
      title = `${fmtDateShort(startIso)} – ${fmtDateShort(endIso)}`;
    } else {
      const d = new Date();
      const first = new Date(d.getFullYear(), d.getMonth() + reportOffset, 1);
      const last = new Date(d.getFullYear(), d.getMonth() + reportOffset + 1, 0);
      const fmt = (dt) => `${dt.getFullYear()}-${String(dt.getMonth()+1).padStart(2,"0")}-${String(dt.getDate()).padStart(2,"0")}`;
      startIso = fmt(first);
      endIso = fmt(last);
      const label = new Intl.DateTimeFormat("fr-FR", { month: "long", year: "numeric" }).format(first);
      title = label.charAt(0).toUpperCase() + label.slice(1);
    }

    const prods = data.productions.filter((p) => p.dateIso >= startIso && p.dateIso <= endIso);
    const incs = data.incidents.filter((i) => i.dateIso >= startIso && i.dateIso <= endIso);
    const movs = data.stockMovements.filter((m) => m.dateIso >= startIso && m.dateIso <= endIso);
    const totals = getTotals(prods);

    let series = [];
    if (reportPeriod === "DAILY") {
      series = SHIFTS.map((sh) => {
        const t = getTotals(prods.filter((p) => p.shift === sh));
        return { shortLabel: sh === "Après-midi" ? "A-M" : sh, fullLabel: sh, ...t };
      });
    } else if (reportPeriod === "WEEKLY") {
      const start = parseIso(startIso);
      for (let i = 0; i < 7; i++) {
        const dt = new Date(start);
        dt.setDate(start.getDate() + i);
        const iso = `${dt.getFullYear()}-${String(dt.getMonth()+1).padStart(2,"0")}-${String(dt.getDate()).padStart(2,"0")}`;
        const t = getTotals(prods.filter((p) => p.dateIso === iso));
        series.push({ shortLabel: fmtWeekday(iso), fullLabel: fmtDateShort(iso), ...t });
      }
    } else {
      for (let w = 1; w <= 4; w++) {
        const items = prods.filter((p) => {
          const dom = Number(p.dateIso.slice(-2)) || 1;
          const bucket = dom <= 7 ? 1 : dom <= 14 ? 2 : dom <= 21 ? 3 : 4;
          return bucket === w;
        });
        const t = getTotals(items);
        series.push({ shortLabel: `Sem ${w}`, fullLabel: `Semaine ${w}`, ...t });
      }
    }

    const shifts = SHIFTS.map((sh) => ({ shift: sh, ...getTotals(prods.filter((p) => p.shift === sh)) }));
    const prodMap = {};
    prods.forEach((p) => {
      if (!prodMap[p.productName]) prodMap[p.productName] = [];
      prodMap[p.productName].push(p);
    });
    const products = Object.entries(prodMap)
      .map(([name, items]) => ({ name, lots: items.length, ...getTotals(items) }))
      .sort((a, b) => b.produced - a.produced);

    return {
      title,
      lotCount: prods.length,
      openInc: incs.filter((i) => i.status !== "Résolu").length,
      resInc: incs.filter((i) => i.status === "Résolu").length,
      downtime: incs.reduce((s, i) => s + (Number(i.downtimeMinutes) || 0), 0),
      inCount: movs.filter((m) => m.type === "ENTREE").length,
      outCount: movs.filter((m) => m.type === "SORTIE").length,
      series,
      shifts,
      products,
      ...totals
    };
  }

  // Gauge SVG
  function gaugeSvg(rate, size = 86) {
    const r = (size - 12) / 2;
    const c = 2 * Math.PI * r;
    const clamped = Math.max(0, Math.min(100, rate));
    const offset = c - (clamped / 100) * c;
    return `
      <svg width="${size}" height="${size}" viewBox="0 0 ${size} ${size}" aria-label="Taux de conformité ${fmtPct(rate)}">
        <circle cx="${size/2}" cy="${size/2}" r="${r}" stroke="rgba(255,255,255,0.18)" stroke-width="9" fill="none"/>
        <circle cx="${size/2}" cy="${size/2}" r="${r}" stroke="#D4AF37" stroke-width="9" stroke-linecap="round"
          stroke-dasharray="${c}" stroke-dashoffset="${offset}" fill="none"
          transform="rotate(-90 ${size/2} ${size/2})"/>
        <text x="50%" y="48%" dominant-baseline="middle" text-anchor="middle" fill="#FFFFFF" font-size="16" font-weight="800">${Math.round(clamped)}%</text>
        <text x="50%" y="66%" dominant-baseline="middle" text-anchor="middle" fill="rgba(255,255,255,0.75)" font-size="8" font-weight="700">CONFORME</text>
      </svg>`;
  }

  // Graphique barres empilées Canvas
  function drawBarChart(canvas, series) {
    if (!canvas) return;
    const dpr = window.devicePixelRatio || 1;
    const rect = canvas.getBoundingClientRect();
    const w = Math.max(260, rect.width || 320);
    const h = 185;
    canvas.width = w * dpr;
    canvas.height = h * dpr;
    const ctx = canvas.getContext("2d");
    ctx.scale(dpr, dpr);
    ctx.clearRect(0, 0, w, h);

    const padBottom = 28;
    const padTop = 10;
    const plotH = h - padBottom - padTop;
    const maxVal = Math.max(100, ...series.map((s) => s.produced));

    // Lignes repères
    ctx.strokeStyle = "#E1E7F0";
    ctx.setLineDash([4, 4]);
    [0.5, 1].forEach((f) => {
      const y = padTop + plotH * (1 - f);
      ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(w, y); ctx.stroke();
    });
    ctx.setLineDash([]);
    ctx.beginPath(); ctx.moveTo(0, padTop + plotH); ctx.lineTo(w, padTop + plotH); ctx.stroke();

    const slotW = w / Math.max(1, series.length);
    const barW = Math.min(34, slotW * 0.5);

    series.forEach((s, i) => {
      const cx = slotW * i + slotW / 2;
      const x = cx - barW / 2;
      if (s.produced > 0) {
        const totalH = (s.produced / maxVal) * plotH;
        const accH = (s.accepted / s.produced) * totalH;
        const rejH = Math.max(s.rejected > 0 ? 4 : 0, (s.rejected / s.produced) * totalH);

        ctx.fillStyle = "#D4AF37";
        roundRect(ctx, x, padTop + plotH - accH, barW, accH, 5);
        ctx.fill();

        if (rejH > 0) {
          ctx.fillStyle = "#B91C1C";
          roundRect(ctx, x, Math.max(padTop, padTop + plotH - accH - rejH - 2), barW, rejH, 4);
          ctx.fill();
        }
      } else {
        ctx.fillStyle = "#DCE3EE";
        roundRect(ctx, x, padTop + plotH - 4, barW, 4, 2);
        ctx.fill();
      }
      ctx.fillStyle = "#4A5D73";
      ctx.font = "600 11px -apple-system, BlinkMacSystemFont, sans-serif";
      ctx.textAlign = "center";
      ctx.fillText(s.shortLabel, cx, h - 8);
    });
  }

  function roundRect(ctx, x, y, width, height, radius) {
    const r = Math.min(radius, width / 2, height / 2);
    ctx.beginPath();
    ctx.moveTo(x + r, y);
    ctx.arcTo(x + width, y, x + width, y + height, r);
    ctx.arcTo(x + width, y + height, x, y + height, r);
    ctx.arcTo(x, y + height, x, y, r);
    ctx.arcTo(x, y, x + width, y, r);
    ctx.closePath();
  }

  // Rendu principal
  function render() {
    const root = document.getElementById("app-root");
    const fab = document.getElementById("global-fab");
    const badge = document.getElementById("incident-nav-badge");
    const openInc = data.incidents.filter((i) => i.status !== "Résolu").length;

    if (openInc > 0) {
      badge.textContent = String(openInc);
      badge.classList.remove("hidden");
    } else {
      badge.classList.add("hidden");
    }

    document.querySelectorAll(".nav-item").forEach((btn) => {
      const t = btn.dataset.tab;
      btn.classList.toggle("active", t === activeTab || (t === "dashboard" && activeTab === "reports"));
    });

    if (["production", "teams", "stock", "incidents"].includes(activeTab)) {
      fab.classList.remove("hidden");
      fab.classList.toggle("fab-danger", activeTab === "incidents");
    } else {
      fab.classList.add("hidden");
    }

    if (activeTab === "dashboard") root.innerHTML = renderDashboard();
    else if (activeTab === "production") root.innerHTML = renderProduction();
    else if (activeTab === "teams") root.innerHTML = renderTeams();
    else if (activeTab === "stock") root.innerHTML = renderStock();
    else if (activeTab === "incidents") root.innerHTML = renderIncidents();
    else if (activeTab === "reports") root.innerHTML = renderReports();

    bindScreenEvents();
  }

  function renderDashboard() {
    const totals = getTotals(data.productions);
    const todayTotals = getTotals(data.productions.filter((p) => p.dateIso === todayIso()));
    const activeEmp = data.employees.filter((e) => e.isActive).length;
    const lowStock = data.stockItems.filter((s) => s.availableQty <= s.minThreshold).length;
    const openInc = data.incidents.filter((i) => i.status !== "Résolu").length;
    const weekly = buildWeeklySeries();
    const lastDay = [...weekly].reverse().find((d) => d.produced > 0) || weekly[weekly.length - 1];

    const installBanner = !isStandalone() ? `
      <div class="install-banner">
        <div class="install-banner-text">
          <strong>Installer M-G FLOW sur Android</strong>
          <span>Accès hors ligne depuis votre écran d'accueil Chrome</span>
        </div>
        <button class="btn btn-gold btn-sm" id="btn-open-install" type="button">
          ${deferredPrompt ? "Installer" : "Guide"}
        </button>
      </div>` : "";

    return `
      <header class="top-header">
        <div class="brand-group">
          <img class="brand-logo" src="./icons/icon-192.png" alt="Logo M-G FLOW" />
          <div>
            <div class="brand-title-row">
              <h1 class="brand-name">M-G FLOW</h1>
              <span class="badge badge-gold badge-dot">Hors ligne</span>
            </div>
            <p class="header-date">${fmtDateFull(todayIso())}</p>
          </div>
        </div>
        <div class="header-actions">
          <button class="icon-btn" id="btn-backup" title="Sauvegarder / Importer JSON" type="button">⇅</button>
          <button class="icon-btn" id="btn-reset" title="Réinitialiser démo" type="button">↻</button>
        </div>
      </header>

      ${installBanner}

      <section class="hero-card">
        <img class="hero-bg" src="./assets/hero.jpg" alt="" />
        <div class="hero-overlay"></div>
        <div class="hero-content">
          <p class="hero-eyebrow">TABLEAU DE BORD</p>
          <p class="hero-value">${fmtInt(totals.produced)} unités</p>
          <p class="hero-sub">${todayTotals.produced > 0 ? `Aujourd'hui : ${fmtInt(todayTotals.produced)} unités (${fmtPct(todayTotals.rate)})` : "Aucune saisie aujourd'hui"}</p>
          <div class="hero-buttons">
            <button class="btn btn-gold btn-sm" id="btn-hero-add" type="button">+ Saisir lot</button>
            <button class="btn btn-outline-light btn-sm" data-goto="reports" type="button">Rapports</button>
          </div>
        </div>
        <div class="hero-gauge">${gaugeSvg(totals.rate)}</div>
      </section>

      <div class="kpi-grid">
        <div class="card kpi-card">
          <div class="kpi-icon" style="background:#E9EEF5;color:#0D1B2A">⚙</div>
          <p class="kpi-value">${fmtInt(totals.produced)}</p>
          <p class="kpi-label">Production totale</p>
          <p class="kpi-sub" style="color:#0D1B2A">${data.productions.length} lots enregistrés</p>
        </div>
        <div class="card kpi-card">
          <div class="kpi-icon" style="background:#DCFCE7;color:#15803D">✓</div>
          <p class="kpi-value">${fmtInt(totals.accepted)}</p>
          <p class="kpi-label">Produits conformes</p>
          <p class="kpi-sub" style="color:#15803D">${fmtPct(totals.rate)} du total</p>
        </div>
        <div class="card kpi-card">
          <div class="kpi-icon" style="background:#FEE2E2;color:#B91C1C">✕</div>
          <p class="kpi-value">${fmtInt(totals.rejected)}</p>
          <p class="kpi-label">Produits rejetés</p>
          <p class="kpi-sub" style="color:#B91C1C">${fmtPct(totals.rejRate)} de perte</p>
        </div>
        <div class="card kpi-card">
          <div class="kpi-icon" style="background:#FBF4DD;color:#8E6F10">★</div>
          <p class="kpi-value">${fmtPct(totals.rate)}</p>
          <p class="kpi-label">Taux de conformité</p>
          <p class="kpi-sub" style="color:#8E6F10">${totals.rate >= 95 ? "Objectif atteint (≥95%)" : "À améliorer (<95%)"}</p>
        </div>
      </div>

      <div class="quick-row">
        <div class="quick-pill" data-goto="teams">
          <span>👥</span>
          <strong>${activeEmp}/${data.employees.length}</strong>
          <span>Employés actifs</span>
        </div>
        <div class="quick-pill ${lowStock > 0 ? "warn" : ""}" data-goto="stock">
          <span>📦</span>
          <strong>${lowStock}</strong>
          <span>${lowStock > 1 ? "Alertes stock" : "Alerte stock"}</span>
        </div>
        <div class="quick-pill ${openInc > 0 ? "danger" : ""}" data-goto="incidents">
          <span>⚠</span>
          <strong>${openInc}</strong>
          <span>Incidents</span>
        </div>
      </div>

      <section class="card">
        <div class="chart-header">
          <h3>Performance quotidienne (7 jours)</h3>
          <div class="chart-legend">
            <span><i class="legend-dot" style="background:#D4AF37"></i>Conformes</span>
            <span><i class="legend-dot" style="background:#B91C1C"></i>Rejetés</span>
          </div>
        </div>
        <div class="chart-tooltip">
          <span><strong>${esc(lastDay.fullLabel)}</strong> • ${fmtInt(lastDay.accepted)} conformes • ${fmtInt(lastDay.rejected)} rejetés</span>
          <strong>${fmtPct(lastDay.rate)}</strong>
        </div>
        <canvas id="dashboard-chart" class="chart-canvas"></canvas>
      </section>

      <div class="card card-navy" data-goto="reports" style="cursor:pointer;display:flex;align-items:center;justify-content:space-between;gap:12px;">
        <div>
          <strong style="font-size:1rem;">Rapports & Statistiques</strong>
          <p style="margin:3px 0 0;font-size:0.78rem;opacity:0.8;">Journaliers, hebdomadaires, mensuels et partage</p>
        </div>
        <span style="color:#D4AF37;font-size:1.4rem;font-weight:800;">→</span>
      </div>

      <div class="section-header">
        <h2>Dernières productions</h2>
        <button class="link-btn" data-goto="production" type="button">Tout voir</button>
      </div>
      ${data.productions.slice(0, 3).map((p) => `
        <div class="card item-card" data-goto="production" style="cursor:pointer">
          <div class="item-top">
            <div>
              <span class="badge badge-navy mono">${esc(p.batchCode)}</span>
              <span class="badge badge-muted">${esc(p.shift)}</span>
              <h3 class="item-title">${esc(p.productName)}</h3>
              <p class="item-meta">${fmtDateShort(p.dateIso)} • ${esc(p.teamName)}</p>
            </div>
            <div style="text-align:right">
              <strong class="mono">${fmtInt(p.producedQty)}</strong>
              <div><span class="badge ${pct(p.acceptedQty, p.producedQty) >= 95 ? "badge-success" : "badge-warning"}">${fmtPct(pct(p.acceptedQty, p.producedQty))}</span></div>
            </div>
          </div>
        </div>`).join("")}
    `;
  }

  function renderProduction() {
    const filtered = data.productions
      .filter((p) => prodShiftFilter === "Tous" || p.shift === prodShiftFilter)
      .filter((p) => !prodQuery.trim() || `${p.productName} ${p.batchCode} ${p.teamName}`.toLowerCase().includes(prodQuery.toLowerCase()))
      .sort((a, b) => (b.dateIso || "").localeCompare(a.dateIso || ""));
    const totals = getTotals(filtered);

    return `
      <header class="top-header">
        <div>
          <h1 class="brand-name" style="font-size:1.5rem">Production</h1>
          <p class="header-date">Lots, quantités conformes/rejetées et taux automatiques</p>
        </div>
      </header>
      <div class="summary-strip">
        <div><strong>${fmtInt(totals.produced)}</strong><span>Total</span></div>
        <div><strong style="color:#4ADE80">${fmtInt(totals.accepted)}</strong><span>Conformes</span></div>
        <div><strong style="color:#F87171">${fmtInt(totals.rejected)}</strong><span>Rejetés</span></div>
        <div><strong style="color:#D4AF37">${fmtPct(totals.rate)}</strong><span>Taux</span></div>
      </div>
      <div class="form-group">
        <input id="prod-search" type="search" placeholder="Rechercher un produit, lot ou équipe..." value="${esc(prodQuery)}" />
      </div>
      <div class="chips-row">
        ${["Tous", ...SHIFTS].map((s) => `<button class="chip ${prodShiftFilter === s ? "active" : ""}" data-prod-shift="${esc(s)}" type="button">${esc(s)}</button>`).join("")}
      </div>
      ${filtered.length === 0 ? `
        <div class="card empty-state">
          <div class="empty-icon">⚙</div>
          <h3>Aucun lot trouvé</h3>
          <p>Enregistrez une nouvelle production avec le bouton +.</p>
        </div>` :
        filtered.map((p) => {
          const r = pct(p.acceptedQty, p.producedQty);
          const rr = pct(p.rejectedQty, p.producedQty);
          return `
            <div class="card item-card">
              <div class="item-top">
                <div>
                  <span class="badge badge-navy mono">${esc(p.batchCode)}</span>
                  <span class="badge badge-muted">${esc(p.shift)}</span>
                  <h3 class="item-title">${esc(p.productName)}</h3>
                  <p class="item-meta">${fmtDateShort(p.dateIso)} • ${esc(p.teamName)}</p>
                </div>
                <div class="item-actions">
                  <button class="icon-btn" data-edit-prod="${p.id}" type="button" title="Modifier">✎</button>
                  <button class="icon-btn" data-del-prod="${p.id}" type="button" title="Supprimer" style="color:#B91C1C">🗑</button>
                </div>
              </div>
              <div class="progress-track" style="background:#FEE2E2">
                <div class="progress-fill" style="width:${r.toFixed(1)}%;background:${r >= 95 ? "#15803D" : "#C9A227"}"></div>
              </div>
              <div class="item-stats">
                <div><span class="item-meta">Produit</span><strong>${fmtInt(p.producedQty)}</strong></div>
                <div><span class="item-meta">Conforme</span><strong style="color:#15803D">${fmtInt(p.acceptedQty)} (${fmtPct(r)})</strong></div>
                <div><span class="item-meta">Rejeté</span><strong style="color:#B91C1C">${fmtInt(p.rejectedQty)} (${fmtPct(rr)})</strong></div>
              </div>
              ${p.notes ? `<p class="item-meta" style="margin-top:8px;padding-top:8px;border-top:1px solid var(--border)">${esc(p.notes)}</p>` : ""}
            </div>`;
        }).join("")}
    `;
  }

  function renderTeams() {
    const teamNames = Array.from(new Set([...TEAMS, ...data.employees.map((e) => e.teamName), ...data.productions.map((p) => p.teamName)]));
    const perfs = teamNames.map((name) => {
      const members = data.employees.filter((e) => e.teamName === name);
      const lots = data.productions.filter((p) => p.teamName === name);
      const t = getTotals(lots);
      const target = members.reduce((s, m) => s + (Number(m.targetUnits) || 0), 0);
      return { name, memberCount: members.length, activeCount: members.filter((e) => e.isActive).length, target, ...t };
    }).sort((a, b) => b.rate - a.rate);

    const emps = data.employees.filter((e) => empShiftFilter === "Tous" || e.shift === empShiftFilter);

    return `
      <header class="top-header">
        <div>
          <h1 class="brand-name" style="font-size:1.5rem">Équipes & Postes</h1>
          <p class="header-date">${data.employees.filter((e) => e.isActive).length} actifs sur ${data.employees.length} employés</p>
        </div>
      </header>
      <div class="segment-bar">
        <button class="segment-btn ${teamsTab === 0 ? "active" : ""}" data-teams-tab="0" type="button">Performance</button>
        <button class="segment-btn ${teamsTab === 1 ? "active" : ""}" data-teams-tab="1" type="button">Employés (${data.employees.length})</button>
      </div>
      ${teamsTab === 0 ? perfs.map((t, i) => `
        <div class="card ${i === 0 ? "card-navy" : ""}">
          <div class="item-top">
            <div>
              <span class="badge ${i === 0 ? "badge-gold" : "badge-muted"}">${i === 0 ? "🏆 #1" : `#${i+1}`}</span>
              <h3 class="item-title" style="color:${i === 0 ? "#FFF" : "inherit"}">${esc(t.name)}</h3>
              <p class="item-meta" style="color:${i === 0 ? "rgba(255,255,255,0.75)" : "inherit"}">${t.activeCount}/${t.memberCount} actifs</p>
            </div>
            <span class="badge ${i === 0 ? "badge-gold" : t.rate >= 95 ? "badge-success" : "badge-warning"}">${fmtPct(t.rate)}</span>
          </div>
          <div class="item-stats">
            <div><span class="item-meta" style="color:${i === 0 ? "rgba(255,255,255,0.7)" : ""}">Produit</span><strong>${fmtInt(t.produced)}</strong></div>
            <div><span class="item-meta" style="color:${i === 0 ? "rgba(255,255,255,0.7)" : ""}">Conformes</span><strong>${fmtInt(t.accepted)}</strong></div>
            <div><span class="item-meta" style="color:${i === 0 ? "rgba(255,255,255,0.7)" : ""}">Objectif</span><strong>${fmtInt(t.target)}</strong></div>
          </div>
          <div class="progress-track" style="background:${i === 0 ? "rgba(255,255,255,0.18)" : "var(--surface-var)"}">
            <div class="progress-fill" style="width:${t.rate.toFixed(1)}%;background:${i === 0 ? "#D4AF37" : "#15803D"}"></div>
          </div>
        </div>`).join("") : `
        <div class="chips-row">
          ${["Tous", ...SHIFTS].map((s) => `<button class="chip ${empShiftFilter === s ? "active" : ""}" data-emp-shift="${esc(s)}" type="button">${esc(s)}</button>`).join("")}
        </div>
        ${emps.map((e) => `
          <div class="card">
            <div class="item-top">
              <div>
                <h3 class="item-title" style="margin-top:0">${esc(e.fullName)}</h3>
                <p class="item-meta">${esc(e.role)} • ${esc(e.teamName)}</p>
                <div style="margin-top:6px;display:flex;gap:6px;flex-wrap:wrap">
                  <span class="badge badge-gold">${esc(e.shift)}</span>
                  <span class="badge badge-dot ${e.isActive ? "badge-success" : "badge-muted"}">${e.isActive ? "Actif" : "Repos"}</span>
                </div>
                ${e.phone ? `<p class="item-meta" style="margin-top:6px">☎ ${esc(e.phone)}</p>` : ""}
              </div>
              <div class="item-actions">
                <button class="icon-btn" data-toggle-emp="${e.id}" title="Activer / Repos" type="button">⇄</button>
                <button class="icon-btn" data-edit-emp="${e.id}" title="Modifier" type="button">✎</button>
                <button class="icon-btn" data-del-emp="${e.id}" title="Supprimer" style="color:#B91C1C" type="button">🗑</button>
              </div>
            </div>
          </div>`).join("")}`}
    `;
  }

  function renderStock() {
    const lowCount = data.stockItems.filter((s) => s.availableQty <= s.minThreshold).length;
    return `
      <header class="top-header">
        <div>
          <h1 class="brand-name" style="font-size:1.5rem">Stock & Matières</h1>
          <p class="header-date">${data.stockItems.length} articles • ${data.stockMovements.length} mouvements</p>
        </div>
      </header>
      ${lowCount > 0 ? `<div class="alert-box">⚠ ${lowCount} article(s) sous le seuil minimum d'alerte.</div>` : ""}
      <div class="segment-bar">
        <button class="segment-btn ${stockTab === 0 ? "active" : ""}" data-stock-tab="0" type="button">Disponible (${data.stockItems.length})</button>
        <button class="segment-btn ${stockTab === 1 ? "active" : ""}" data-stock-tab="1" type="button">Mouvements (${data.stockMovements.length})</button>
      </div>
      ${stockTab === 0 ? data.stockItems.map((it) => {
        const low = it.availableQty <= it.minThreshold;
        const ref = Math.max(it.minThreshold * 3, it.availableQty, 1);
        const fill = Math.min(100, (it.availableQty / ref) * 100);
        return `
          <div class="card item-card ${low ? "low-stock" : ""}">
            <div class="item-top">
              <div>
                <span class="badge badge-muted">${esc(it.category)}</span>
                ${low ? `<span class="badge badge-warning badge-dot">Stock bas</span>` : ""}
                <h3 class="item-title">${esc(it.name)}</h3>
                ${it.supplier ? `<p class="item-meta">Fournisseur : ${esc(it.supplier)}</p>` : ""}
              </div>
              <div class="item-actions">
                <button class="icon-btn" data-edit-stock="${it.id}" title="Modifier" type="button">✎</button>
                <button class="icon-btn" data-del-stock="${it.id}" title="Supprimer" style="color:#B91C1C" type="button">🗑</button>
              </div>
            </div>
            <div class="item-stats" style="align-items:baseline">
              <div><strong style="font-size:1.3rem;color:${low ? "#B45309" : "inherit"}">${fmtQty(it.availableQty)} ${esc(it.unit)}</strong></div>
              <span class="item-meta">Seuil min : ${fmtQty(it.minThreshold)} ${esc(it.unit)}</span>
            </div>
            <div class="progress-track">
              <div class="progress-fill" style="width:${fill.toFixed(1)}%;background:${low ? "#B45309" : "#15803D"}"></div>
            </div>
            <div class="modal-footer" style="margin-top:10px">
              <button class="btn btn-navy btn-sm" data-mov-in="${it.id}" type="button">+ Entrée</button>
              <button class="btn btn-outline-danger btn-sm" data-mov-out="${it.id}" type="button">− Sortie</button>
            </div>
          </div>`;
      }).join("") : data.stockMovements.map((m) => {
        const isIn = m.type === "ENTREE";
        return `
          <div class="card" style="display:flex;justify-content:space-between;align-items:center;gap:10px">
            <div>
              <strong style="font-size:0.95rem">${esc(m.stockItemName)}</strong>
              <p class="item-meta">${fmtDateShort(m.dateIso)} • ${esc(m.reason)}</p>
            </div>
            <div style="text-align:right">
              <strong class="mono" style="color:${isIn ? "#15803D" : "#B91C1C"}">${isIn ? "+" : "−"}${fmtQty(m.quantity)} ${esc(m.unit)}</strong>
              <p class="item-meta">${isIn ? "Entrée" : "Sortie"}</p>
            </div>
          </div>`;
      }).join("")}
    `;
  }

  function renderIncidents() {
    const filtered = data.incidents.filter((i) => incidentStatusFilter === "Tous" || i.status === incidentStatusFilter);
    const open = data.incidents.filter((i) => i.status === "Ouvert").length;
    const prog = data.incidents.filter((i) => i.status === "En cours").length;
    const res = data.incidents.filter((i) => i.status === "Résolu").length;
    const dt = data.incidents.reduce((s, i) => s + (Number(i.downtimeMinutes) || 0), 0);

    return `
      <header class="top-header">
        <div>
          <h1 class="brand-name" style="font-size:1.5rem">Incidents & Pannes</h1>
          <p class="header-date">Signalement des arrêts machines et problèmes qualité</p>
        </div>
      </header>
      <div class="summary-strip">
        <div><strong style="color:#F87171">${open}</strong><span>Ouverts</span></div>
        <div><strong style="color:#FBBF24">${prog}</strong><span>En cours</span></div>
        <div><strong style="color:#4ADE80">${res}</strong><span>Résolus</span></div>
        <div><strong style="color:#D4AF37">${fmtDuration(dt)}</strong><span>Arrêt</span></div>
      </div>
      <div class="chips-row">
        ${["Tous", ...INCIDENT_STATUSES].map((s) => `<button class="chip ${incidentStatusFilter === s ? "active" : ""}" data-inc-filter="${esc(s)}" type="button">${esc(s)}</button>`).join("")}
      </div>
      ${filtered.map((inc) => {
        const sevCls = inc.severity === "Critique" ? "badge-danger" : inc.severity === "Moyenne" ? "badge-warning" : "badge-info";
        const stCls = inc.status === "Ouvert" ? "badge-danger" : inc.status === "En cours" ? "badge-warning" : "badge-success";
        return `
          <div class="card item-card severity-${esc(inc.severity)}">
            <div class="item-top">
              <div>
                <span class="badge badge-dot ${sevCls}">${esc(inc.severity)}</span>
                <span class="badge ${stCls}">${esc(inc.status)}</span>
                <h3 class="item-title">${esc(inc.title)}</h3>
                <p class="item-meta">🔧 ${esc(inc.machineName)} • ⏱ ${fmtDuration(inc.downtimeMinutes)}</p>
              </div>
              <div class="item-actions">
                <button class="icon-btn" data-edit-inc="${inc.id}" title="Modifier" type="button">✎</button>
                <button class="icon-btn" data-del-inc="${inc.id}" title="Supprimer" style="color:#B91C1C" type="button">🗑</button>
              </div>
            </div>
            <p class="item-meta" style="margin:8px 0;color:var(--text-primary)">${esc(inc.description)}</p>
            <div class="item-stats" style="align-items:center">
              <span class="item-meta">${fmtDateShort(inc.dateIso)} • ${esc(inc.category)}</span>
              ${inc.status === "Ouvert" ? `<button class="btn btn-navy btn-sm" data-inc-status="${inc.id}|En cours" type="button">Prendre en charge</button>` :
                inc.status === "En cours" ? `<button class="btn btn-success btn-sm" data-inc-status="${inc.id}|Résolu" type="button">Marquer résolu</button>` :
                `<button class="btn btn-outline btn-sm" data-inc-status="${inc.id}|Ouvert" type="button">Rouvrir</button>`}
            </div>
          </div>`;
      }).join("")}
    `;
  }

  function renderReports() {
    const r = buildReport();
    const periodLabels = { DAILY: "Journalier", WEEKLY: "Hebdomadaire", MONTHLY: "Mensuel" };
    return `
      <header class="top-header">
        <div class="brand-group">
          <button class="icon-btn" data-goto="dashboard" type="button" aria-label="Retour">←</button>
          <div>
            <h1 class="brand-name" style="font-size:1.4rem">Rapports</h1>
            <p class="header-date">Bilans et statistiques hors ligne</p>
          </div>
        </div>
        <button class="icon-btn" id="btn-share-report" type="button" title="Partager">↗</button>
      </header>
      <div class="segment-bar">
        ${["DAILY", "WEEKLY", "MONTHLY"].map((p) => `<button class="segment-btn ${reportPeriod === p ? "active" : ""}" data-report-period="${p}" type="button">${periodLabels[p]}</button>`).join("")}
      </div>
      <div class="card" style="display:flex;justify-content:space-between;align-items:center;padding:8px 10px">
        <button class="icon-btn" id="btn-rep-prev" type="button">‹</button>
        <strong style="font-size:0.9rem">${esc(r.title)}</strong>
        <button class="icon-btn" id="btn-rep-next" type="button" ${reportOffset >= 0 ? "disabled style='opacity:0.35'" : ""}>›</button>
      </div>
      <section class="hero-card" style="margin-bottom:12px">
        <div class="hero-content">
          <p class="hero-eyebrow">SYNTHÈSE ${periodLabels[reportPeriod].toUpperCase()}</p>
          <p class="hero-value">${fmtInt(r.produced)} unités</p>
          <p class="hero-sub">${r.lotCount} lot(s) • ${fmtInt(r.accepted)} conformes • ${fmtInt(r.rejected)} rejetés (${fmtPct(r.rejRate)})</p>
        </div>
        <div class="hero-gauge">${gaugeSvg(r.rate)}</div>
      </section>
      <div class="quick-row">
        <div class="quick-pill"><strong>${r.openInc}/${r.openInc + r.resInc}</strong><span>Incidents actifs</span></div>
        <div class="quick-pill"><strong>${fmtDuration(r.downtime)}</strong><span>Arrêt total</span></div>
        <div class="quick-pill"><strong>+${r.inCount} / −${r.outCount}</strong><span>Flux stock</span></div>
      </div>
      <section class="card">
        <div class="chart-header"><h3>Évolution sur la période</h3></div>
        <canvas id="report-chart" class="chart-canvas"></canvas>
      </section>
      <section class="card">
        <h3 style="margin:0 0 10px;font-size:0.95rem">Performance par poste</h3>
        ${r.shifts.map((s) => `
          <div style="margin-bottom:10px">
            <div style="display:flex;justify-content:space-between;font-size:0.82rem">
              <strong>${esc(s.shift)}</strong>
              <span class="mono">${fmtInt(s.produced)} u. • ${fmtPct(s.rate)}</span>
            </div>
            <div class="progress-track">
              <div class="progress-fill" style="width:${s.rate.toFixed(1)}%;background:${s.rate >= 95 ? "#15803D" : "#C9A227"}"></div>
            </div>
          </div>`).join("")}
      </section>
      <div class="section-header"><h2>Détail par produit</h2></div>
      ${r.products.length === 0 ? `<div class="card empty-state"><p>Aucune donnée sur cette période.</p></div>` :
        r.products.map((p) => `
          <div class="card">
            <div class="item-top">
              <div><strong>${esc(p.name)}</strong><p class="item-meta">${p.lots} lot(s)</p></div>
              <span class="badge ${p.rate >= 95 ? "badge-success" : "badge-warning"}">${fmtPct(p.rate)}</span>
            </div>
            <div class="item-stats mono">
              <span>Total: ${fmtInt(p.produced)}</span>
              <span style="color:#15803D">OK: ${fmtInt(p.accepted)}</span>
              <span style="color:#B91C1C">Rejet: ${fmtInt(p.rejected)}</span>
            </div>
          </div>`).join("")}
      <button class="btn btn-navy btn-block" id="btn-export-report" type="button">↗ Exporter / Partager le rapport</button>
    `;
  }

  // Formulaires modaux
  function openProductionModal(existing = null) {
    openModal(`
      <div class="modal-header">
        <h2>${existing ? "Modifier le lot" : "Nouvelle production"}</h2>
        <button class="icon-btn" id="m-close" type="button">✕</button>
      </div>
      <div class="chips-row">
        ${COMMON_PRODUCTS.map((p) => `<button class="chip" data-pick-prod="${esc(p)}" type="button">${esc(p)}</button>`).join("")}
      </div>
      <div class="form-group"><label>Nom du produit *</label><input id="f-product" value="${esc(existing?.productName || "")}" placeholder="Ex : Huile de Palme Raffinée 1L" /></div>
      <div class="form-row">
        <div class="form-group"><label>Code lot (auto)</label><input id="f-batch" value="${esc(existing?.batchCode || "")}" placeholder="LOT-202" /></div>
        <div class="form-group"><label>Date *</label><input id="f-date" type="date" value="${esc(existing?.dateIso || todayIso())}" /></div>
      </div>
      <div class="form-row">
        <div class="form-group"><label>Poste</label><select id="f-shift">${SHIFTS.map((s) => `<option ${existing?.shift === s ? "selected" : ""}>${esc(s)}</option>`).join("")}</select></div>
        <div class="form-group"><label>Équipe</label><select id="f-team">${TEAMS.map((t) => `<option ${existing?.teamName === t ? "selected" : ""}>${esc(t)}</option>`).join("")}</select></div>
      </div>
      <div class="form-group"><label>Quantité produite *</label><input id="f-total" type="number" min="1" value="${existing ? existing.producedQty : ""}" /></div>
      <div class="form-row">
        <div class="form-group"><label>Conformes *</label><input id="f-acc" type="number" min="0" value="${existing ? existing.acceptedQty : ""}" /></div>
        <div class="form-group"><label>Rejetés *</label><input id="f-rej" type="number" min="0" value="${existing ? existing.rejectedQty : ""}" /></div>
      </div>
      <div id="f-auto" class="auto-calc-box">Calcul automatique : renseignez les quantités</div>
      <div class="form-group"><label>Observations</label><textarea id="f-notes">${esc(existing?.notes || "")}</textarea></div>
      <div id="f-err" class="error-box hidden"></div>
      <div class="modal-footer">
        <button class="btn btn-outline" id="m-cancel" type="button">Annuler</button>
        <button class="btn btn-navy" id="m-save" type="button">Enregistrer</button>
      </div>
    `, (sheet) => {
      const fTotal = sheet.querySelector("#f-total");
      const fAcc = sheet.querySelector("#f-acc");
      const fRej = sheet.querySelector("#f-rej");
      const fAuto = sheet.querySelector("#f-auto");
      const fErr = sheet.querySelector("#f-err");

      function updateAuto() {
        const p = Number(fTotal.value) || 0;
        const a = Number(fAcc.value) || 0;
        const r = Number(fRej.value) || 0;
        const bal = p > 0 && a + r === p;
        fAuto.className = `auto-calc-box ${bal ? "balanced" : ""}`;
        fAuto.textContent = p > 0
          ? `Conforme : ${fmtPct(pct(a, p))} • Rejet : ${fmtPct(pct(r, p))}`
          : "Calcul automatique : renseignez les quantités";
      }
      fTotal.oninput = updateAuto;
      fAcc.oninput = () => {
        const p = parseInt(fTotal.value, 10);
        const a = parseInt(fAcc.value, 10);
        if (!Number.isNaN(p) && !Number.isNaN(a) && a <= p) fRej.value = String(p - a);
        updateAuto();
      };
      fRej.oninput = () => {
        const p = parseInt(fTotal.value, 10);
        const r = parseInt(fRej.value, 10);
        if (!Number.isNaN(p) && !Number.isNaN(r) && r <= p) fAcc.value = String(p - r);
        updateAuto();
      };
      updateAuto();
      sheet.querySelectorAll("[data-pick-prod]").forEach((b) => {
        b.onclick = () => { sheet.querySelector("#f-product").value = b.dataset.pickProd; };
      });
      sheet.querySelector("#m-close").onclick = closeModal;
      sheet.querySelector("#m-cancel").onclick = closeModal;
      sheet.querySelector("#m-save").onclick = () => {
        const productName = sheet.querySelector("#f-product").value.trim();
        const batchCode = (sheet.querySelector("#f-batch").value.trim() || `LOT-${String(Date.now()).slice(-3)}`).toUpperCase();
        const dateIso = sheet.querySelector("#f-date").value;
        const shift = sheet.querySelector("#f-shift").value;
        const teamName = sheet.querySelector("#f-team").value;
        const producedQty = parseInt(fTotal.value, 10);
        const acceptedQty = parseInt(fAcc.value, 10);
        const rejectedQty = parseInt(fRej.value, 10);
        const notes = sheet.querySelector("#f-notes").value.trim();
        let err = "";
        if (!productName) err = "Veuillez saisir le nom du produit.";
        else if (!dateIso) err = "Veuillez choisir une date valide.";
        else if (!producedQty || producedQty <= 0) err = "La quantité produite doit être supérieure à 0.";
        else if (Number.isNaN(acceptedQty) || acceptedQty < 0 || Number.isNaN(rejectedQty) || rejectedQty < 0) err = "Quantités invalides.";
        else if (acceptedQty + rejectedQty !== producedQty) err = `Conformes (${acceptedQty}) + rejetés (${rejectedQty}) doit égaler ${producedQty}.`;
        if (err) { fErr.textContent = err; fErr.classList.remove("hidden"); return; }

        if (existing) {
          Object.assign(existing, { productName, batchCode, dateIso, shift, teamName, producedQty, acceptedQty, rejectedQty, notes });
          showToast("Lot mis à jour.");
        } else {
          data.productions.unshift({ id: nextId(data.productions), productName, batchCode, dateIso, shift, teamName, producedQty, acceptedQty, rejectedQty, notes });
          showToast("Production enregistrée.");
        }
        saveData(data);
        closeModal();
        render();
      };
    });
  }

  function openEmployeeModal(existing = null) {
    openModal(`
      <div class="modal-header">
        <h2>${existing ? "Modifier l'employé" : "Ajouter un employé"}</h2>
        <button class="icon-btn" id="m-close" type="button">✕</button>
      </div>
      <div class="form-group"><label>Nom complet *</label><input id="e-name" value="${esc(existing?.fullName || "")}" /></div>
      <div class="form-group"><label>Poste</label><select id="e-role">${ROLES.map((r) => `<option ${existing?.role === r ? "selected" : ""}>${esc(r)}</option>`).join("")}</select></div>
      <div class="form-row">
        <div class="form-group"><label>Équipe</label><select id="e-team">${TEAMS.map((t) => `<option ${existing?.teamName === t ? "selected" : ""}>${esc(t)}</option>`).join("")}</select></div>
        <div class="form-group"><label>Horaire / Quart</label><select id="e-shift">${SHIFTS.map((s) => `<option ${existing?.shift === s ? "selected" : ""}>${esc(s)}</option>`).join("")}</select></div>
      </div>
      <div class="form-row">
        <div class="form-group"><label>Téléphone</label><input id="e-phone" value="${esc(existing?.phone || "")}" /></div>
        <div class="form-group"><label>Objectif (u.)</label><input id="e-target" type="number" min="0" value="${existing?.targetUnits ?? 1000}" /></div>
      </div>
      <div id="e-err" class="error-box hidden"></div>
      <div class="modal-footer">
        <button class="btn btn-outline" id="m-cancel" type="button">Annuler</button>
        <button class="btn btn-navy" id="m-save" type="button">Enregistrer</button>
      </div>
    `, (sheet) => {
      sheet.querySelector("#m-close").onclick = closeModal;
      sheet.querySelector("#m-cancel").onclick = closeModal;
      sheet.querySelector("#m-save").onclick = () => {
        const fullName = sheet.querySelector("#e-name").value.trim();
        if (fullName.length < 2) {
          const e = sheet.querySelector("#e-err");
          e.textContent = "Veuillez saisir le nom complet.";
          e.classList.remove("hidden");
          return;
        }
        const payload = {
          fullName,
          role: sheet.querySelector("#e-role").value,
          teamName: sheet.querySelector("#e-team").value,
          shift: sheet.querySelector("#e-shift").value,
          phone: sheet.querySelector("#e-phone").value.trim(),
          targetUnits: Math.max(0, parseInt(sheet.querySelector("#e-target").value, 10) || 0),
          isActive: existing ? existing.isActive : true
        };
        if (existing) Object.assign(existing, payload);
        else data.employees.push({ id: nextId(data.employees), ...payload });
        saveData(data);
        closeModal();
        showToast("Employé enregistré.");
        render();
      };
    });
  }

  function openStockItemModal(existing = null) {
    openModal(`
      <div class="modal-header">
        <h2>${existing ? "Modifier l'article" : "Nouvel article"}</h2>
        <button class="icon-btn" id="m-close" type="button">✕</button>
      </div>
      <div class="form-group"><label>Désignation *</label><input id="s-name" value="${esc(existing?.name || "")}" /></div>
      <div class="form-row">
        <div class="form-group"><label>Catégorie</label><select id="s-cat">${STOCK_CATEGORIES.map((c) => `<option ${existing?.category === c ? "selected" : ""}>${esc(c)}</option>`).join("")}</select></div>
        <div class="form-group"><label>Unité</label><select id="s-unit">${STOCK_UNITS.map((u) => `<option ${existing?.unit === u ? "selected" : ""}>${esc(u)}</option>`).join("")}</select></div>
      </div>
      <div class="form-row">
        <div class="form-group"><label>Quantité *</label><input id="s-qty" type="number" step="0.1" min="0" value="${existing?.availableQty ?? 0}" /></div>
        <div class="form-group"><label>Seuil alerte *</label><input id="s-min" type="number" step="0.1" min="0" value="${existing?.minThreshold ?? 50}" /></div>
      </div>
      <div class="form-group"><label>Fournisseur</label><input id="s-sup" value="${esc(existing?.supplier || "")}" /></div>
      <div id="s-err" class="error-box hidden"></div>
      <div class="modal-footer">
        <button class="btn btn-outline" id="m-cancel" type="button">Annuler</button>
        <button class="btn btn-navy" id="m-save" type="button">Enregistrer</button>
      </div>
    `, (sheet) => {
      sheet.querySelector("#m-close").onclick = closeModal;
      sheet.querySelector("#m-cancel").onclick = closeModal;
      sheet.querySelector("#m-save").onclick = () => {
        const name = sheet.querySelector("#s-name").value.trim();
        const availableQty = parseFloat(sheet.querySelector("#s-qty").value);
        const minThreshold = parseFloat(sheet.querySelector("#s-min").value);
        const errEl = sheet.querySelector("#s-err");
        if (!name) { errEl.textContent = "Désignation obligatoire."; errEl.classList.remove("hidden"); return; }
        if (Number.isNaN(availableQty) || availableQty < 0 || Number.isNaN(minThreshold) || minThreshold < 0) {
          errEl.textContent = "Quantités invalides."; errEl.classList.remove("hidden"); return;
        }
        const payload = {
          name,
          category: sheet.querySelector("#s-cat").value,
          unit: sheet.querySelector("#s-unit").value,
          availableQty,
          minThreshold,
          supplier: sheet.querySelector("#s-sup").value.trim()
        };
        if (existing) Object.assign(existing, payload);
        else data.stockItems.push({ id: nextId(data.stockItems), ...payload });
        saveData(data);
        closeModal();
        showToast("Stock mis à jour.");
        render();
      };
    });
  }

  function openMovementModal(item, type) {
    openModal(`
      <div class="modal-header">
        <h2>${type === "ENTREE" ? "Entrée de stock" : "Sortie de stock"}</h2>
        <button class="icon-btn" id="m-close" type="button">✕</button>
      </div>
      <p class="item-meta" style="margin-bottom:12px">${esc(item.name)} • Disponible : <strong>${fmtQty(item.availableQty)} ${esc(item.unit)}</strong></p>
      <div class="form-group"><label>Quantité (${esc(item.unit)}) *</label><input id="mv-qty" type="number" step="0.1" min="0.1" /></div>
      <div class="form-group"><label>Date</label><input id="mv-date" type="date" value="${todayIso()}" /></div>
      <div class="form-group"><label>Motif / Référence</label><input id="mv-reason" placeholder="${type === "ENTREE" ? "Livraison fournisseur" : "Consommation ligne A"}" /></div>
      <div id="mv-err" class="error-box hidden"></div>
      <div class="modal-footer">
        <button class="btn btn-outline" id="m-cancel" type="button">Annuler</button>
        <button class="btn ${type === "ENTREE" ? "btn-navy" : "btn-danger"}" id="m-save" type="button">Valider</button>
      </div>
    `, (sheet) => {
      sheet.querySelector("#m-close").onclick = closeModal;
      sheet.querySelector("#m-cancel").onclick = closeModal;
      sheet.querySelector("#m-save").onclick = () => {
        const qty = parseFloat(sheet.querySelector("#mv-qty").value);
        const errEl = sheet.querySelector("#mv-err");
        if (Number.isNaN(qty) || qty <= 0) { errEl.textContent = "La quantité doit être supérieure à 0."; errEl.classList.remove("hidden"); return; }
        if (type === "SORTIE" && qty > item.availableQty) { errEl.textContent = `Stock insuffisant (${fmtQty(item.availableQty)} ${item.unit}).`; errEl.classList.remove("hidden"); return; }
        item.availableQty = type === "ENTREE" ? item.availableQty + qty : item.availableQty - qty;
        data.stockMovements.unshift({
          id: nextId(data.stockMovements),
          stockItemId: item.id,
          stockItemName: item.name,
          type,
          quantity: qty,
          unit: item.unit,
          dateIso: sheet.querySelector("#mv-date").value || todayIso(),
          reason: sheet.querySelector("#mv-reason").value.trim() || (type === "ENTREE" ? "Entrée de stock" : "Sortie production")
        });
        saveData(data);
        closeModal();
        showToast(type === "ENTREE" ? "Entrée enregistrée." : "Sortie enregistrée.");
        render();
      };
    });
  }

  function openIncidentModal(existing = null) {
    openModal(`
      <div class="modal-header">
        <h2>${existing ? "Modifier l'incident" : "Signaler un incident"}</h2>
        <button class="icon-btn" id="m-close" type="button">✕</button>
      </div>
      <div class="form-group"><label>Titre *</label><input id="i-title" value="${esc(existing?.title || "")}" /></div>
      <div class="form-group"><label>Machine / Ligne *</label><input id="i-mach" value="${esc(existing?.machineName || "")}" /></div>
      <div class="form-row">
        <div class="form-group"><label>Catégorie</label><select id="i-cat">${INCIDENT_CATEGORIES.map((c) => `<option ${existing?.category === c ? "selected" : ""}>${esc(c)}</option>`).join("")}</select></div>
        <div class="form-group"><label>Gravité</label><select id="i-sev">${INCIDENT_SEVERITIES.map((s) => `<option ${existing?.severity === s ? "selected" : ""}>${esc(s)}</option>`).join("")}</select></div>
      </div>
      <div class="form-row">
        <div class="form-group"><label>Date</label><input id="i-date" type="date" value="${esc(existing?.dateIso || todayIso())}" /></div>
        <div class="form-group"><label>Arrêt (min)</label><input id="i-dt" type="number" min="0" value="${existing?.downtimeMinutes ?? 0}" /></div>
      </div>
      <div class="form-group"><label>Description *</label><textarea id="i-desc">${esc(existing?.description || "")}</textarea></div>
      <div id="i-err" class="error-box hidden"></div>
      <div class="modal-footer">
        <button class="btn btn-outline" id="m-cancel" type="button">Annuler</button>
        <button class="btn btn-danger" id="m-save" type="button">Enregistrer</button>
      </div>
    `, (sheet) => {
      sheet.querySelector("#m-close").onclick = closeModal;
      sheet.querySelector("#m-cancel").onclick = closeModal;
      sheet.querySelector("#m-save").onclick = () => {
        const title = sheet.querySelector("#i-title").value.trim();
        const machineName = sheet.querySelector("#i-mach").value.trim();
        const description = sheet.querySelector("#i-desc").value.trim();
        const errEl = sheet.querySelector("#i-err");
        if (!title || !machineName || description.length < 5) {
          errEl.textContent = "Titre, machine et description sont obligatoires.";
          errEl.classList.remove("hidden");
          return;
        }
        const payload = {
          title,
          machineName,
          category: sheet.querySelector("#i-cat").value,
          severity: sheet.querySelector("#i-sev").value,
          status: existing ? existing.status : "Ouvert",
          dateIso: sheet.querySelector("#i-date").value || todayIso(),
          downtimeMinutes: Math.max(0, parseInt(sheet.querySelector("#i-dt").value, 10) || 0),
          description
        };
        if (existing) Object.assign(existing, payload);
        else data.incidents.unshift({ id: nextId(data.incidents), ...payload });
        saveData(data);
        closeModal();
        showToast("Incident enregistré.");
        render();
      };
    });
  }

  function openInstallGuideModal() {
    openModal(`
      <div class="modal-header">
        <h2>Installer sur Android (Chrome)</h2>
        <button class="icon-btn" id="m-close" type="button">✕</button>
      </div>
      ${deferredPrompt ? `<button class="btn btn-gold btn-block" id="btn-trigger-prompt" style="margin-bottom:14px" type="button">Installer M-G FLOW maintenant</button>` : ""}
      <div class="install-step"><span class="step-num">1</span><div><strong>Ouvrez dans Google Chrome</strong><p class="item-meta">Assurez-vous que l'adresse commence par https://.</p></div></div>
      <div class="install-step"><span class="step-num">2</span><div><strong>Touchez le menu Chrome (⋮)</strong><p class="item-meta">En haut à droite de l'écran sur votre téléphone Android.</p></div></div>
      <div class="install-step"><span class="step-num">3</span><div><strong>Choisissez « Ajouter à l'écran d'accueil »</strong><p class="item-meta">Ou « Installer l'application » si Chrome affiche l'option directe.</p></div></div>
      <div class="install-step"><span class="step-num">4</span><div><strong>Confirmez « Installer »</strong><p class="item-meta">L'icône dorée M-G FLOW apparaît sur votre écran d'accueil et fonctionne hors ligne.</p></div></div>
      <div class="modal-footer">
        <button class="btn btn-navy" id="m-cancel" type="button">Compris</button>
      </div>
    `, (sheet) => {
      sheet.querySelector("#m-close").onclick = closeModal;
      sheet.querySelector("#m-cancel").onclick = closeModal;
      const trig = sheet.querySelector("#btn-trigger-prompt");
      if (trig) {
        trig.onclick = async () => {
          if (!deferredPrompt) return;
          deferredPrompt.prompt();
          await deferredPrompt.userChoice;
          deferredPrompt = null;
          closeModal();
          render();
        };
      }
    });
  }

  function openBackupModal() {
    openModal(`
      <div class="modal-header">
        <h2>Sauvegarde & Import JSON</h2>
        <button class="icon-btn" id="m-close" type="button">✕</button>
      </div>
      <p class="item-meta" style="margin-bottom:12px">Exportez vos données hors ligne ou importez une sauvegarde JSON provenant de l'application Android M-G FLOW.</p>
      <button class="btn btn-navy btn-block" id="btn-dl-json" type="button" style="margin-bottom:10px">Télécharger la sauvegarde (.json)</button>
      <div class="form-group">
        <label>Importer un fichier JSON</label>
        <input id="f-import-json" type="file" accept="application/json,.json" />
      </div>
      <div id="bk-err" class="error-box hidden"></div>
      <div class="modal-footer"><button class="btn btn-outline" id="m-cancel" type="button">Fermer</button></div>
    `, (sheet) => {
      sheet.querySelector("#m-close").onclick = closeModal;
      sheet.querySelector("#m-cancel").onclick = closeModal;
      sheet.querySelector("#btn-dl-json").onclick = () => {
        const blob = new Blob([JSON.stringify(data, null, 2)], { type: "application/json" });
        const a = document.createElement("a");
        a.href = URL.createObjectURL(blob);
        a.download = `mg-flow-sauvegarde-${todayIso()}.json`;
        a.click();
        URL.revokeObjectURL(a.href);
        showToast("Sauvegarde téléchargée.");
      };
      sheet.querySelector("#f-import-json").onchange = (ev) => {
        const file = ev.target.files?.[0];
        if (!file) return;
        const reader = new FileReader();
        reader.onload = () => {
          try {
            const parsed = JSON.parse(String(reader.result));
            if (!Array.isArray(parsed.productions) || !Array.isArray(parsed.stockItems)) throw new Error("Structure invalide");
            data = {
              productions: parsed.productions || [],
              employees: parsed.employees || [],
              stockItems: parsed.stockItems || [],
              stockMovements: parsed.stockMovements || [],
              incidents: parsed.incidents || []
            };
            saveData(data);
            closeModal();
            showToast("Données importées avec succès.");
            render();
          } catch (_) {
            const err = sheet.querySelector("#bk-err");
            err.textContent = "Fichier JSON invalide.";
            err.classList.remove("hidden");
          }
        };
        reader.readAsText(file);
      };
    });
  }

  function shareCurrentReport() {
    const r = buildReport();
    const label = reportPeriod === "DAILY" ? "Journalier" : reportPeriod === "WEEKLY" ? "Hebdomadaire" : "Mensuel";
    const text = [
      `M-G FLOW — Rapport ${label}`,
      `Période : ${r.title}`,
      `Production totale : ${fmtInt(r.produced)} unités (${r.lotCount} lots)`,
      `Conformes : ${fmtInt(r.accepted)} (${fmtPct(r.rate)})`,
      `Rejetés : ${fmtInt(r.rejected)} (${fmtPct(r.rejRate)})`,
      `Incidents : ${r.openInc} ouverts / ${r.resInc} résolus (${fmtDuration(r.downtime)})`,
      `Flux stock : ${r.inCount} entrées • ${r.outCount} sorties`
    ].join("\n");

    if (navigator.share) {
      navigator.share({ title: `M-G FLOW — Rapport ${label}`, text }).catch(() => {});
    } else if (navigator.clipboard) {
      navigator.clipboard.writeText(text).then(() => showToast("Rapport copié dans le presse-papiers."));
    } else {
      showToast("Partage non supporté par ce navigateur.");
    }
  }

  function bindScreenEvents() {
    document.querySelectorAll("[data-goto]").forEach((el) => {
      el.onclick = () => { activeTab = el.dataset.goto; render(); window.scrollTo(0, 0); };
    });

    const installBtn = document.getElementById("btn-open-install");
    if (installBtn) {
      installBtn.onclick = () => openInstallGuideModal();
    }
    const backupBtn = document.getElementById("btn-backup");
    if (backupBtn) backupBtn.onclick = openBackupModal;
    const resetBtn = document.getElementById("btn-reset");
    if (resetBtn) {
      resetBtn.onclick = () => {
        if (window.confirm("Réinitialiser toutes les données avec l'exemple initial M-G FLOW ?")) {
          data = seedData();
          saveData(data);
          showToast("Données de démonstration réinitialisées.");
          render();
        }
      };
    }
    const heroAdd = document.getElementById("btn-hero-add");
    if (heroAdd) heroAdd.onclick = () => openProductionModal(null);

    // Production
    const search = document.getElementById("prod-search");
    if (search) {
      search.oninput = (e) => { prodQuery = e.target.value; render(); const s = document.getElementById("prod-search"); if (s) { s.focus(); s.setSelectionRange(prodQuery.length, prodQuery.length); } };
    }
    document.querySelectorAll("[data-prod-shift]").forEach((b) => { b.onclick = () => { prodShiftFilter = b.dataset.prodShift; render(); }; });
    document.querySelectorAll("[data-edit-prod]").forEach((b) => { b.onclick = () => openProductionModal(data.productions.find((x) => x.id === Number(b.dataset.editProd))); });
    document.querySelectorAll("[data-del-prod]").forEach((b) => {
      b.onclick = () => {
        if (!window.confirm("Supprimer ce lot ?")) return;
        data.productions = data.productions.filter((x) => x.id !== Number(b.dataset.delProd));
        saveData(data); showToast("Lot supprimé."); render();
      };
    });

    // Équipes
    document.querySelectorAll("[data-teams-tab]").forEach((b) => { b.onclick = () => { teamsTab = Number(b.dataset.teamsTab); render(); }; });
    document.querySelectorAll("[data-emp-shift]").forEach((b) => { b.onclick = () => { empShiftFilter = b.dataset.empShift; render(); }; });
    document.querySelectorAll("[data-toggle-emp]").forEach((b) => {
      b.onclick = () => {
        const emp = data.employees.find((x) => x.id === Number(b.dataset.toggleEmp));
        if (emp) { emp.isActive = !emp.isActive; saveData(data); render(); }
      };
    });
    document.querySelectorAll("[data-edit-emp]").forEach((b) => { b.onclick = () => openEmployeeModal(data.employees.find((x) => x.id === Number(b.dataset.editEmp))); });
    document.querySelectorAll("[data-del-emp]").forEach((b) => {
      b.onclick = () => {
        if (!window.confirm("Retirer cet employé ?")) return;
        data.employees = data.employees.filter((x) => x.id !== Number(b.dataset.delEmp));
        saveData(data); showToast("Employé retiré."); render();
      };
    });

    // Stock
    document.querySelectorAll("[data-stock-tab]").forEach((b) => { b.onclick = () => { stockTab = Number(b.dataset.stockTab); render(); }; });
    document.querySelectorAll("[data-mov-in]").forEach((b) => { b.onclick = () => openMovementModal(data.stockItems.find((x) => x.id === Number(b.dataset.movIn)), "ENTREE"); });
    document.querySelectorAll("[data-mov-out]").forEach((b) => { b.onclick = () => openMovementModal(data.stockItems.find((x) => x.id === Number(b.dataset.movOut)), "SORTIE"); });
    document.querySelectorAll("[data-edit-stock]").forEach((b) => { b.onclick = () => openStockItemModal(data.stockItems.find((x) => x.id === Number(b.dataset.editStock))); });
    document.querySelectorAll("[data-del-stock]").forEach((b) => {
      b.onclick = () => {
        if (!window.confirm("Supprimer cet article et ses mouvements ?")) return;
        const id = Number(b.dataset.delStock);
        data.stockItems = data.stockItems.filter((x) => x.id !== id);
        data.stockMovements = data.stockMovements.filter((m) => m.stockItemId !== id);
        saveData(data); showToast("Article supprimé."); render();
      };
    });

    // Incidents
    document.querySelectorAll("[data-inc-filter]").forEach((b) => { b.onclick = () => { incidentStatusFilter = b.dataset.incFilter; render(); }; });
    document.querySelectorAll("[data-inc-status]").forEach((b) => {
      b.onclick = () => {
        const [id, st] = b.dataset.incStatus.split("|");
        const inc = data.incidents.find((x) => x.id === Number(id));
        if (inc) { inc.status = st; saveData(data); showToast(`Statut : ${st}`); render(); }
      };
    });
    document.querySelectorAll("[data-edit-inc]").forEach((b) => { b.onclick = () => openIncidentModal(data.incidents.find((x) => x.id === Number(b.dataset.editInc))); });
    document.querySelectorAll("[data-del-inc]").forEach((b) => {
      b.onclick = () => {
        if (!window.confirm("Supprimer cet incident ?")) return;
        data.incidents = data.incidents.filter((x) => x.id !== Number(b.dataset.delInc));
        saveData(data); showToast("Incident supprimé."); render();
      };
    });

    // Rapports
    document.querySelectorAll("[data-report-period]").forEach((b) => {
      b.onclick = () => { reportPeriod = b.dataset.reportPeriod; reportOffset = 0; render(); };
    });
    const prev = document.getElementById("btn-rep-prev");
    if (prev) prev.onclick = () => { reportOffset -= 1; render(); };
    const next = document.getElementById("btn-rep-next");
    if (next) next.onclick = () => { if (reportOffset < 0) { reportOffset += 1; render(); } };
    const sh1 = document.getElementById("btn-share-report");
    if (sh1) sh1.onclick = shareCurrentReport;
    const sh2 = document.getElementById("btn-export-report");
    if (sh2) sh2.onclick = shareCurrentReport;

    // Graphiques Canvas
    if (activeTab === "dashboard") drawBarChart(document.getElementById("dashboard-chart"), buildWeeklySeries());
    if (activeTab === "reports") drawBarChart(document.getElementById("report-chart"), buildReport().series);
  }

  // Navigation globale + FAB
  document.querySelectorAll(".nav-item").forEach((btn) => {
    btn.addEventListener("click", () => {
      activeTab = btn.dataset.tab;
      render();
      window.scrollTo(0, 0);
    });
  });

  document.getElementById("global-fab").addEventListener("click", () => {
    if (activeTab === "production") openProductionModal(null);
    else if (activeTab === "teams") openEmployeeModal(null);
    else if (activeTab === "stock") openStockItemModal(null);
    else if (activeTab === "incidents") openIncidentModal(null);
  });

  // Support raccourcis manifest (#production, #stock, #incidents, #rapports)
  const hashMap = { "#production": "production", "#stock": "stock", "#incidents": "incidents", "#rapports": "reports", "#equipes": "teams" };
  if (hashMap[window.location.hash]) activeTab = hashMap[window.location.hash];

  window.addEventListener("resize", () => {
    if (activeTab === "dashboard") drawBarChart(document.getElementById("dashboard-chart"), buildWeeklySeries());
    if (activeTab === "reports") drawBarChart(document.getElementById("report-chart"), buildReport().series);
  });

  render();
})();
