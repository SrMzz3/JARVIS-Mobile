(() => {
  const status = document.querySelector("#oauth-status");
  const params = new URLSearchParams(window.location.search);
  const connected = params.get("connected");
  const failed = params.get("oauth_error");
  if (status && connected) {
    const labels = {google: "Google", github: "GitHub", zoom: "Zoom", whatsapp: "WhatsApp Business"};
    status.textContent = (labels[connected] || connected) + " conectado ao JARVIS. Volte ao aplicativo para atualizar os serviços.";
    status.hidden = false;
    status.classList.add("success");
  } else if (status && failed) {
    const labels = {google: "Google", github: "GitHub", zoom: "Zoom", whatsapp: "WhatsApp Business"};
    status.textContent = "Não foi possível conectar " + (labels[failed] || failed) + ". Volte ao aplicativo e tente novamente.";
    status.hidden = false;
    status.classList.add("error");
  }
  if (connected || failed) window.history.replaceState({}, "", window.location.pathname + window.location.hash);

  const button = document.querySelector(".core");
  const order = ["listening", "processing", "responding", "idle"];
  let index = 0;
  button.addEventListener("click", () => {
    const next = order[index++ % order.length];
    if (window.JarvisCore) window.JarvisCore.pulse(next, next === "idle" ? 0 : 3200);
  });
})();
