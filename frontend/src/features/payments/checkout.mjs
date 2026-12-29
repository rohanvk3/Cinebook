// The hosted fields belong to Razorpay. Only the signed result goes back to CineBook.
export async function openCheckout(Razorpay, order, customer, seconds, signal) {
  if (signal.aborted) throw Error("Checkout closed.");
  let gateway,
    cancel,
    finished = false;
  try {
    return await new Promise((resolve, reject) => {
      cancel = () => reject(new DOMException("Payment closed", "AbortError"));
      signal.addEventListener("abort", cancel, { once: true });
      // Standard Checkout owns the responsive overlay and all payment fields.
      gateway = new Razorpay({
        key: order.key,
        name: order.name,
        image: new URL("/cinebook.png", window.location.origin).href,
        amount: order.amount,
        currency: order.currency,
        order_id: order.order_id,
        redirect: false,
        description: "Cinema tickets & refreshments",
        theme: { color: "#6740d6", backdrop_color: "rgba(9,7,19,0.55)" },
        prefill: {
          name: customer.name,
          ...(!customer.email.endsWith(".test") && { email: customer.email }),
        },
        timeout: seconds,
        retry: { enabled: false },
        handler: (proof) => {
          finished = true;
          resolve(proof);
        },
        modal: {
          escape: true,
          backdropclose: false,
          ondismiss: () => {
            finished = true;
            cancel();
          },
        },
      });
      gateway.on("payment.failed", () => {
        reject(Error("Payment failed. Try again before the hold expires."));
      });
      gateway.open();
    });
  } finally {
    signal.removeEventListener("abort", cancel);
    if (!finished) gateway?.close();
  }
}
