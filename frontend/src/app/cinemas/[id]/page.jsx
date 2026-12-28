import Detail from "@/features/cinemas/CinemaDetails";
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
