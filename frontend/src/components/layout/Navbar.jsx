"use client";
import { usePathname } from "next/navigation";
import { useApp } from "@/providers/AppContext";
import Avatar from "@/features/account/Avatar";
import { Theme } from "@/components/ui/Theme";
import { Spinner } from "@/components/ui/Progress";
import Link from "next/link";
import {
  Search as Lens,
  Ticket,
  MapPin,
  ChevronDown,
  UserRound,
  Bookmark,
  Clapperboard,
  Building2,
  LayoutDashboard,
} from "lucide-react";

export default function Navbar() {
  const path = usePathname();
  const { city, me, open, login, signingIn } = useApp();
  const links = [
    ["/movies", "Movies", Clapperboard],
    ["/cinemas", "Cinemas", Building2],
    ["/tickets", "My bookings", Ticket],
    ["/saved", "Saved", Bookmark],
  ];
  if (me?.role === "ADMIN") links.push(["/admin", "Admin", LayoutDashboard]);
  if (me?.role === "OWNER") links.push(["/owner", "Desk", LayoutDashboard]);
  return (
    <header className={path === "/" ? "nightNav" : ""}>
      <nav className="wrap row">
        <Link className="brand row" href="/">
          <i>
            <Ticket size={25} strokeWidth={2.5} />
          </i>
          CineBook
        </Link>
        <div className="links row">
          {links.map(([href, title, Icon]) => (
            <Link
              key={href}
              className={
                path.startsWith(href) || (path === "/" && href === "/movies")
                  ? "active"
                  : ""
              }
              href={href}
            >
              <Icon size={18} />
              {title}
            </Link>
          ))}
        </div>
        <button
          className="searchbtn"
          onClick={() => open("search")}
          aria-label="Search"
        >
          <Lens size={18} />
          <span>Search movies, cinemas</span>
        </button>
        <button className="location" onClick={() => open("city")}>
          <MapPin size={17} />
          {city}
          <ChevronDown size={14} />
        </button>
        <Theme />
        {signingIn ? (
          <span className="avatar" aria-label="Signing you in">
            <Spinner label={<span className="sr-only">Signing you in…</span>} />
          </span>
        ) : me ? (
          <Link
            href="/account"
            className="avatar"
            aria-label="My profile"
            title="My profile"
          >
            <Avatar
              value={me.avatar}
              initials={
                me.name?.trim()?.[0]?.toUpperCase() || <UserRound size={17} />
              }
            />
          </Link>
        ) : (
          <button className="primary signin" onClick={login}>
            <UserRound size={16} />
            Sign in
          </button>
        )}
      </nav>
    </header>
  );
}
