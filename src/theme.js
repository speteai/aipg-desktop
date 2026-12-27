// The looks of the app. Loaded in the head, so the page is drawn in the chosen
// theme from the first frame; the quick prompt window loads it too.
// A new theme needs one entry here and its rules under :root[data-theme="<id>"].
// `show` holds the colours of the small preview in Settings: ground, card, text, main button.
// `bright`: the ground is light, so Android draws the clock and battery signs dark on it.
const THEMES = [
  { id: "dark", name: "Dark", note: "Warm graphite, orange accent", show: ["#141311", "#24221e", "#ece9e2", "#ff9900"] },
  { id: "light", name: "Light", note: "Warm paper, orange accent", bright: true, show: ["#f6f4ef", "#fdfcfa", "#1c1a17", "#ff9900"] },
  { id: "peach", name: "Peach", note: "Colour patches, one dark card, yellow button", bright: true, show: ["#ffe9df", "#1c1424", "#fff7f2", "#ffd23f"] },
];
const THEME_KEY = "aipg_theme";
function currentTheme() {
  let id = null;
  try { id = localStorage.getItem(THEME_KEY); } catch (e) {}
  return THEMES.find((t) => t.id === id) || THEMES[0];
}
function applyTheme() {
  const t = currentTheme();
  document.documentElement.setAttribute("data-theme", t.id);
  // the strips behind the status bar and the navigation bar belong to Android (MainActivity.kt)
  try { if (window.AppBars) window.AppBars.set(t.show[0], !!t.bright); } catch (e) {}
}
function chooseTheme(id) {
  try { localStorage.setItem(THEME_KEY, id); } catch (e) {}
  applyTheme();
}
applyTheme();
// chosen in the other window
window.addEventListener("storage", (e) => { if (!e.key || e.key === THEME_KEY) applyTheme(); });
