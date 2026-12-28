import { paymentsApi } from "@/services/payments";
import { openCheckout } from "./checkout.mjs";

let loading;
function loadCheckout() {
  if (window.Razorpay) return Promise.resolve();
  if (loading) return loading;
  loading = new Promise((resolve, reject) => {
    const script = document.createElement("script");
    const timer = setTimeout(failed, 15000);
    function failed() {
      clearTimeout(timer);
      script.remove();
      loading = null;
      reject(Error("Couldn’t load Razorpay. Check your connection and retry."));
    }
    script.onload = () => {
      if (!window.Razorpay) return failed();
      clearTimeout(timer);
      resolve();
    };
    script.onerror = failed;
    script.src = "https://checkout.razorpay.com/v1/checkout.js";
    document.head.appendChild(script);
  });
  return loading;
}

export async function checkout(id, customer, seconds, stage, signal) {
  const deadline = Date.now() + seconds * 1000;
  let cancel;
  const closed = new Promise((_, reject) => {
    cancel = () => reject(Error("Checkout closed."));
    signal.addEventListener("abort", cancel, { once: true });
  });
  let order;
  try {
    stage("Loading payment options…");
    await Promise.race([loadCheckout(), closed]);
    if (signal.aborted) throw Error("Checkout closed.");
    stage("Creating order…");
    order = await Promise.race([paymentsApi.order(id), closed]);
  } finally {
    signal.removeEventListener("abort", cancel);
  }
  const remaining = Math.floor((deadline - Date.now()) / 1000);
  if (remaining <= 0) throw Error("Your seat hold expired.");
  stage("Waiting for payment…");
  return openCheckout(window.Razorpay, order, customer, remaining, signal);
}
