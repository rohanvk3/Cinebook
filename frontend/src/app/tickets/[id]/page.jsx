import Detail from "@/features/booking/checkout/Checkout";
import { Suspense } from "react";

export function generateStaticParams() {
  return [{ id: "open" }];
}

export default function DetailPage() {
  return (
    <Suspense fallback={null}>
      <Detail />
    </Suspense>
  );
}
