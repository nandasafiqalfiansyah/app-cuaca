const API_BASE = "https://gempa.ndav.my.id";

const state = {
  city: "jakarta",
  activeTab: "cuaca",
  forecast: null,
  quakeSummary: null,
  alerts: null,
};

function escapeHtml(value) {
  return String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

async function fetchJson(path) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { Accept: "application/json" },
  });
  if (!response.ok) {
    throw new Error(`HTTP ${response.status}`);
  }
  return response.json();
}

function updateClock() {
  const clockEl = document.getElementById("phoneClock");
  if (!clockEl) return;
  const now = new Date();
  clockEl.textContent = now.toLocaleTimeString("id-ID", {
    hour: "2-digit",
    minute: "2-digit",
  });
}

function renderPhoneScreen() {
  const body = document.getElementById("phoneBody");
  if (!body) return;

  if (state.activeTab === "cuaca") {
    const f = state.forecast;
    const cityLabel = f ? `${f.location.name}, ${f.location.admin1 || "Indonesia"}` : "Jakarta, DKI Jakarta";
    const temp = f ? Math.round(f.current.temperature) : 31;
    const feels = f ? Math.round(f.current.apparentTemperature) : 36;
    const cond = f ? f.current.conditionLabel : "Berawan Sebagian";
    const wind = f ? `${Math.round(f.current.windSpeed)} km/j · ${f.current.windCompass}` : "8 km/j · Barat";
    const hum = f ? `${Math.round(f.current.humidity)}%` : "72%";
    const hours = (f?.hourly || []).slice(0, 4);
    const quakeAlert = state.alerts?.earthquakeAlert;

    body.innerHTML = `
      <div>
        <span class="p-city-pill">⌖ ${escapeHtml(cityLabel)}</span>
      </div>
      <div class="p-hero-row">
        <div>
          <div class="p-temp">${temp}°</div>
          <div class="p-cond">${escapeHtml(cond)}</div>
          <div class="p-sub">Terasa ${feels}° · Kelembapan ${hum}</div>
        </div>
        <div style="font-size:2.7rem;line-height:1;">⛅</div>
      </div>
      ${
        quakeAlert
          ? `<div class="p-alert-strip">
              <strong>${escapeHtml(quakeAlert.title || "Gempa Terkini BMKG")}</strong>
              <div class="p-sub" style="margin-top:2px;">${escapeHtml(quakeAlert.body || "")}</div>
            </div>`
          : ""
      }
      <div class="p-card">
        <div class="p-sub" style="font-weight:700;color:#fff;">Prakiraan 12 Jam</div>
        <div class="p-hourly-row">
          ${
            hours.length
              ? hours
                  .map(
                    (h) => `
                <div class="p-hour-box">
                  <div>${escapeHtml(h.hourLabel)}</div>
                  <strong>${Math.round(h.temperature)}°</strong>
                  <div style="color:#5ae4ff;">💧${h.precipitationProbability}%</div>
                </div>`
                  )
                  .join("")
              : `<div class="p-hour-box"><div>13:00</div><strong>31°</strong><div>💧40%</div></div>
                 <div class="p-hour-box"><div>14:00</div><strong>30°</strong><div>💧55%</div></div>
                 <div class="p-hour-box"><div>15:00</div><strong>29°</strong><div>💧68%</div></div>
                 <div class="p-hour-box"><div>16:00</div><strong>28°</strong><div>💧75%</div></div>`
          }
        </div>
      </div>
      <div class="p-card" style="display:flex;justify-content:space-between;align-items:center;">
        <div>
          <div class="p-sub">Angin &amp; Arah</div>
          <strong style="font-size:0.86rem;">${escapeHtml(wind)}</strong>
        </div>
        <span class="p-bmkg-badge">✓ BMKG · Open-Meteo</span>
      </div>
    `;
    return;
  }

  if (state.activeTab === "gempa") {
    const q = state.quakeSummary?.latest;
    const mag = q?.Magnitude || "5.2";
    const wilayah = q?.Wilayah || "Pusat gempa berada di wilayah Indonesia";
    const waktu = q?.dateTime?.wib || `${q?.Tanggal || ""} ${q?.Jam || ""}`.trim() || "Real-time WIB";
    const depth = q?.Kedalaman || "10 km";
    const shakemap = q?.shakemapUrl || "";

    body.innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:center;">
        <strong style="font-size:1rem;">Pantau Gempa</strong>
        <span class="p-bmkg-badge">✓ Sumber: BMKG</span>
      </div>
      <div class="p-card" style="display:flex;gap:10px;align-items:center;">
        <div class="p-mag-badge">
          <span style="font-size:0.56rem;color:#ffc845;">MAG</span>
          <span>${escapeHtml(mag)}</span>
        </div>
        <div style="min-width:0;">
          <div style="font-size:0.82rem;font-weight:700;line-height:1.3;">${escapeHtml(wilayah)}</div>
          <div class="p-sub" style="margin-top:3px;color:#5ae4ff;">${escapeHtml(waktu)}</div>
          <div class="p-sub">Kedalaman ${escapeHtml(depth)}</div>
        </div>
      </div>
      ${
        shakemap
          ? `<div class="p-card" style="padding:8px;">
              <div class="p-sub" style="margin-bottom:6px;font-weight:600;">Peta Guncangan BMKG (Shakemap)</div>
              <img class="p-shakemap-img" src="${escapeHtml(shakemap)}" alt="Peta guncangan gempa BMKG" />
            </div>`
          : `<div class="p-card">
              <div class="p-sub">Potensi: ${escapeHtml(q?.Potensi || "Tidak berpotensi tsunami")}</div>
            </div>`
      }
      <div class="p-card" style="display:flex;justify-content:space-between;font-size:0.75rem;">
        <span>Dirasakan: <strong>${state.quakeSummary?.counts?.felt ?? 15}</strong></span>
        <span>M ≥ 5.0: <strong>${state.quakeSummary?.counts?.recent ?? 15}</strong></span>
      </div>
    `;
    return;
  }

  if (state.activeTab === "peringatan") {
    const weatherAlert = state.alerts?.weatherAlert;
    const quakeAlert = state.alerts?.earthquakeAlert;
    const statusText = weatherAlert || quakeAlert ? "STATUS WASPADA" : "STATUS AMAN";
    const statusColor = weatherAlert || quakeAlert ? "#ff9e2c" : "#3ee0a0";

    body.innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:center;">
        <strong style="font-size:1rem;">Peringatan Dini</strong>
        <span class="p-bmkg-badge">✓ BMKG InaTEWS</span>
      </div>
      <div class="p-card" style="border-color:${statusColor};background:rgba(255,255,255,0.1);">
        <div style="font-size:0.74rem;font-weight:800;color:${statusColor};">${statusText}</div>
        <div class="p-sub" style="margin-top:3px;color:#fff;">
          Notifikasi otomatis aktif untuk cuaca ekstrem &amp; gempa bumi baru.
        </div>
      </div>
      <div class="p-card">
        <div style="font-size:0.8rem;font-weight:700;">
          ${weatherAlert ? escapeHtml(weatherAlert.title || "Peringatan Cuaca") : "Kondisi Cuaca Aman"}
        </div>
        <div class="p-sub" style="margin-top:4px;">
          ${
            weatherAlert
              ? escapeHtml(weatherAlert.body || weatherAlert.message || "")
              : "Tidak ada peringatan cuaca ekstrem aktif untuk kota terpilih."
          }
        </div>
      </div>
      <div class="p-card">
        <div style="font-size:0.8rem;font-weight:700;color:#ffc845;">
          ${quakeAlert ? escapeHtml(quakeAlert.title || "Gempa BMKG") : "Info Gempa BMKG"}
        </div>
        <div class="p-sub" style="margin-top:4px;">
          ${escapeHtml(quakeAlert?.body || "Terhubung langsung ke feed gempa BMKG InaTEWS.")}
        </div>
      </div>
    `;
    return;
  }

  // Tab Kota
  body.innerHTML = `
    <div style="position:relative;border-radius:16px;overflow:hidden;height:96px;">
      <img src="assets/archipelago.jpg" alt="Kepulauan Indonesia" style="width:100%;height:100%;object-fit:cover;" />
      <div style="position:absolute;inset:0;background:linear-gradient(180deg,transparent,rgba(7,21,38,0.85));padding:10px;display:flex;flex-direction:column;justify-content:flex-end;">
        <strong style="font-size:0.95rem;">Jelajah Kota</strong>
        <span class="p-sub">Prakiraan akurat seluruh Nusantara</span>
      </div>
    </div>
    <div class="p-card" style="border-color:rgba(90,228,255,0.6);">
      <strong style="font-size:0.82rem;color:#5ae4ff;">⌖ Lokasi Saat Ini (GPS)</strong>
      <div class="p-sub">Deteksi cuaca presisi di sekitar Anda</div>
    </div>
    <div class="p-card">
      <div class="p-sub" style="margin-bottom:6px;font-weight:700;color:#fff;">7 Kota Cepat Indonesia</div>
      <div style="display:flex;flex-wrap:wrap;gap:6px;font-size:0.72rem;">
        ${["Jakarta", "Bandung", "Surabaya", "Yogyakarta", "Denpasar", "Medan", "Makassar"]
          .map((c) => `<span class="p-city-pill" style="padding:4px 9px;">${c}</span>`)
          .join("")}
      </div>
    </div>
  `;
}

function renderLiveWeatherPanel() {
  const f = state.forecast;
  if (!f) return;

  document.getElementById("liveCityName").textContent = `${f.location.name}, ${f.location.admin1 || f.location.country || "Indonesia"}`;
  document.getElementById("liveWeatherStatus").textContent = `Live · ${f.timezoneAbbreviation || "WIB"}`;
  document.getElementById("liveTemp").textContent = `${Math.round(f.current.temperature)}°`;
  document.getElementById("liveCondition").textContent = f.current.conditionLabel || "Cerah";
  document.getElementById("liveFeels").textContent = `Terasa ${Math.round(f.current.apparentTemperature)}° · Kelembapan ${Math.round(f.current.humidity)}%`;
  document.getElementById("liveWind").textContent = `${Math.round(f.current.windSpeed)} km/j (${f.current.windCompass || "-"})`;
  document.getElementById("livePressure").textContent = `${Math.round(f.current.pressure)} hPa`;
  document.getElementById("liveCloud").textContent = `${Math.round(f.current.cloudCover)}%`;
  document.getElementById("livePrecip").textContent = `${Number(f.current.precipitation || 0).toFixed(1)} mm`;

  const dailyEl = document.getElementById("liveDailyStrip");
  dailyEl.innerHTML = (f.daily || [])
    .slice(0, 5)
    .map(
      (d) => `
      <div class="daily-pill">
        <div>${escapeHtml(d.dayLabel)}</div>
        <strong>${Math.round(d.tempMax)}° / ${Math.round(d.tempMin)}°</strong>
        <div style="color:#5ae4ff;">💧 ${d.precipitationProbabilityMax}%</div>
      </div>`
    )
    .join("");
}

function renderLiveQuakePanel() {
  const q = state.quakeSummary?.latest;
  if (!q) return;

  document.getElementById("liveQuakeRegion").textContent = q.Wilayah || "Wilayah Indonesia";
  document.getElementById("liveQuakeMag").textContent = `M ${q.Magnitude || "-"}`;
  document.getElementById("liveQuakeTime").textContent = q.dateTime?.wib || `${q.Tanggal || ""} ${q.Jam || ""}`.trim();
  document.getElementById("liveQuakeDepth").textContent = q.Kedalaman || "-";
  document.getElementById("liveQuakeCoord").textContent = `${q.Lintang || ""} · ${q.Bujur || ""}`.trim();
  document.getElementById("liveQuakeTsunami").textContent = q.tsunamiWarning
    ? "POTENSI TSUNAMI"
    : q.Potensi || "Tidak berpotensi tsunami";

  const feltWrap = document.getElementById("liveQuakeFeltWrap");
  const feltEl = document.getElementById("liveQuakeFelt");
  if (q.Dirasakan && q.Dirasakan !== "-") {
    feltWrap.hidden = false;
    feltEl.textContent = q.Dirasakan;
  } else {
    feltWrap.hidden = true;
  }

  const mapsLink = document.getElementById("liveQuakeMaps");
  if (q.mapsUrl) {
    mapsLink.href = q.mapsUrl;
  }
}

async function loadCityData(citySlug) {
  state.city = citySlug;
  document.getElementById("liveWeatherStatus").textContent = "Memuat…";

  try {
    const [forecastRes, alertsRes] = await Promise.all([
      fetchJson(`/api/weather/forecast?city=${encodeURIComponent(citySlug)}`),
      fetchJson(`/api/alerts?city=${encodeURIComponent(citySlug)}`),
    ]);

    if (forecastRes?.ok && forecastRes.data) {
      state.forecast = forecastRes.data;
      renderLiveWeatherPanel();
    }
    if (alertsRes?.ok && alertsRes.data) {
      state.alerts = alertsRes.data;
    }
    renderPhoneScreen();
  } catch (err) {
    document.getElementById("liveWeatherStatus").textContent = "Mode Offline";
    renderPhoneScreen();
  }
}

async function loadEarthquakeSummary() {
  try {
    const res = await fetchJson("/api/earthquakes/summary");
    if (res?.ok && res.data) {
      state.quakeSummary = res.data;
      renderLiveQuakePanel();
      renderPhoneScreen();
    }
  } catch (err) {
    document.getElementById("liveQuakeRegion").textContent =
      "Buka aplikasi Android AwanCuaca atau situs BMKG untuk data gempa terkini.";
  }
}

function initInteractions() {
  document.querySelectorAll(".phone-tab").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll(".phone-tab").forEach((b) => {
        b.classList.remove("active");
        b.setAttribute("aria-selected", "false");
      });
      btn.classList.add("active");
      btn.setAttribute("aria-selected", "true");
      state.activeTab = btn.dataset.tab || "cuaca";
      renderPhoneScreen();
    });
  });

  document.querySelectorAll(".city-chip").forEach((chip) => {
    chip.addEventListener("click", () => {
      document.querySelectorAll(".city-chip").forEach((c) => c.classList.remove("active"));
      chip.classList.add("active");
      loadCityData(chip.dataset.city || "jakarta");
    });
  });
}

document.addEventListener("DOMContentLoaded", () => {
  updateClock();
  setInterval(updateClock, 30000);
  initInteractions();
  renderPhoneScreen();
  loadCityData("jakarta");
  loadEarthquakeSummary();
});
