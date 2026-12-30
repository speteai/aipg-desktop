// Full or Lite. Loaded in the head, so the page is drawn in the chosen mode from the first frame.
// Lite leaves out everything that is only there for running a worker. Those parts of the page carry
// data-only="full"; data-only="lite" is shown in Lite alone (rules in styles.css).
const MODE_KEY = "aipg_mode";
function lite() { return document.documentElement.getAttribute("data-mode") === "lite"; }
function applyMode() {
  let m = null;
  try { m = localStorage.getItem(MODE_KEY); } catch (e) {}
  document.documentElement.setAttribute("data-mode", m === "lite" ? "lite" : "full");
}
applyMode();
