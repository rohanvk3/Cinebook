import Link from "next/link";

export default function Footer() {
  return (
    <footer>
      <div className="wrap between">
        <b>CineBook</b>
        <div className="staffLinks row">
          <Link href="/owner">Theatre owner</Link>
          <Link href="/admin">Admin</Link>
        </div>
        <span>Demo screenings · All times in IST</span>
      </div>
    </footer>
  );
}
