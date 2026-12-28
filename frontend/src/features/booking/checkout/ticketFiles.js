import { bookingApi } from "@/services/booking";

export const emailFile = (id) => ticketFile(id, "email");
export const receiptFile = (id) => ticketFile(id, "receipt");
export const pdfFile = (id) => ticketFile(id, "pdf");
async function ticketFile(id, format) {
  const r = await bookingApi.download(id, format);
  if (!r.ok)
    throw Error("This ticket is unavailable. Refresh and check its status.");
  const link = document.createElement("a");
  link.href = URL.createObjectURL(await r.blob());
  link.download =
    "CineBook-" +
    id +
    (format === "receipt"
      ? "-receipt.pdf"
      : format === "pdf"
        ? ".pdf"
        : ".eml");
  link.click();
  setTimeout(() => URL.revokeObjectURL(link.href), 15000);
}
