"use client";
import Avatar from "./Avatar";
import AvatarEditor from "./AvatarEditor";
import styles from "./Profile.module.css";
import { bookingApi } from "@/services/booking";
import { catalogApi } from "@/services/catalog";
import { authApi } from "@/services/auth";
import { useState } from "react";
import Link from "next/link";
import {
  BadgeCheck,
  Camera,
  Bookmark,
  Building2,
  ChevronRight,
  Clapperboard,
  LogOut,
  MapPin,
  PencilLine,
  ShieldCheck,
  Ticket,
  X,
} from "lucide-react";
import { useApp } from "@/providers/AppContext";
import { Back } from "@/components/ui/Back";
import { Guard } from "@/components/common/Guard";
import { Poster } from "@/components/common/Poster";
import CinemaPhoto from "@/features/cinemas/CinemaPhoto";
import { State } from "@/components/ui/State";
import { Action } from "@/components/ui/Progress";
import { useLoad } from "@/hooks/useLoad";
import { detailLink } from "@/lib/links";
import { when, find, status } from "@/utils/format";

export default function Account() {
  return (
    <Guard>
      <Profile />
    </Guard>
  );
}

function Profile() {
  const {
    me,
    user,
    saved,
    movies,
    venues,
    city,
    changeCity,
    run,
    notify,
    signout,
    busy,
  } = useApp();
  const [editor, edit] = useState(null);
  const editing = editor === "name";
  const [confirm, ask] = useState(false);
  const bookings = useLoad(bookingApi.historyPath),
    favourites = useLoad(catalogApi.favouritesPath);
  const watchlist = movies.filter((m) => saved.includes(m.id));
  const cinemas = venues.filter((v) => favourites.data?.includes(v.id));
  const name = me.name?.trim() || me.email.split("@")[0];
  const initials = name
    .split(/\s+/)
    .slice(0, 2)
    .map((word) => Array.from(word)[0])
    .join("")
    .toUpperCase();
  const next = bookings.data
    ?.filter((t) => status(t) === "Confirmed")
    .sort((a, b) => Date.parse(a.starts) - Date.parse(b.starts))[0];
  const film = next && find(movies, next.movie);
  function update(e) {
    e.preventDefault();
    const value = new FormData(e.currentTarget).get("name").trim();
    if (!value) return notify("Enter a display name.");
    run("saveName", async () => {
      user(await authApi.updateProfile(value));
      edit(null);
      notify("Profile updated");
    });
  }
  return (
    <div className={styles.profilePage}>
      <Back />
      <div className={styles.profileCover}>
        <div className={styles.profileInitials}>
          <Avatar value={me.avatar} initials={initials} />
        </div>
        <div className={styles.profileIdentity}>
          <small>MY PROFILE</small>
          <h1>{name}</h1>
          <div>{me.email}</div>
          {me.verified && (
            <span className="row">
              <BadgeCheck size={16} />
              Verified email
            </span>
          )}
        </div>
        <div className={styles.profileActions}>
          <button
            disabled={busy}
            className="glass btn"
            aria-expanded={editing}
            onClick={() => edit(editing ? null : "name")}
          >
            {editing ? <X size={16} /> : <PencilLine size={16} />}
            {editing ? "Cancel" : "Edit profile"}
          </button>
          <button
            disabled={busy}
            className="glass btn"
            aria-expanded={editor === "avatar"}
            onClick={() => edit(editor === "avatar" ? null : "avatar")}
          >
            <Camera size={16} /> Change avatar
          </button>
        </div>
        <Ticket
          className={styles.profileStamp}
          aria-hidden="true"
          strokeWidth={1.2}
        />
      </div>
      {editor === "avatar" && (
        <AvatarEditor initials={initials} close={() => edit(null)} />
      )}
      {editing && (
        <form className={"panel" + " " + styles.profileEdit} onSubmit={update}>
          <label>
            Display name
            <input
              autoFocus
              autoComplete="name"
              name="name"
              maxLength={60}
              defaultValue={name}
              required
            />
          </label>
          <Action className="primary" task="saveName" progress="Saving…">
            Save changes
          </Action>
        </form>
      )}
      <div className={styles.profileColumns}>
        <div className={styles.profileStack}>
          <section className="panel">
            <div className="between">
              <h2>
                <Ticket />
                My bookings
              </h2>
              <Link className="link" href="/tickets">
                View all <ChevronRight size={16} />
              </Link>
            </div>
            {!bookings.data ? (
              <State {...bookings} label="Finding tickets…" />
            ) : next ? (
              <Link
                className={"row" + " " + styles.nextFilm}
                href={detailLink("tickets", next.id)}
              >
                {film && <Poster movie={film} small />}
                <div>
                  <small>NEXT SHOW</small>
                  <h3>{next.title}</h3>
                  <p>{when(next.starts)}</p>
                  <p>
                    {next.name} · Seats {next.seats}
                  </p>
                </div>
                <ChevronRight className="ml-auto" size={20} />
              </Link>
            ) : (
              <div className={styles.profileEmpty}>
                <p>No upcoming shows booked.</p>
                <Link className="link" href="/movies">
                  Explore movies <ChevronRight size={15} />
                </Link>
              </div>
            )}
          </section>
          <section className="panel">
            <div className="between">
              <h2>
                <Bookmark />
                Watchlist
              </h2>
              <Link className="link" href="/saved">
                View all ({watchlist.length}) <ChevronRight size={16} />
              </Link>
            </div>
            {watchlist.length ? (
              <div className={styles.profilePosters}>
                {watchlist.slice(0, 4).map((m) => (
                  <Link key={m.id} href={detailLink("movies", m.id)}>
                    <Poster movie={m} />
                    <b>{m.title}</b>
                  </Link>
                ))}
              </div>
            ) : (
              <div className={styles.profileEmpty}>
                <p>Tap the bookmark on a film to save it here.</p>
                <Link className="link" href="/movies">
                  Find a film <ChevronRight size={15} />
                </Link>
              </div>
            )}
          </section>
          <section className="panel">
            <h2>
              <Building2 />
              Favourite cinemas
            </h2>
            {!favourites.data ? (
              <State {...favourites} label="Finding cinemas…" />
            ) : cinemas.length ? (
              cinemas.map((v) => (
                <Link
                  className={styles.profileItem}
                  href={detailLink("cinemas", v.id)}
                  key={v.id}
                >
                  <CinemaPhoto id={v.id} thumbnail />
                  <span>
                    {v.name}
                    <small>{v.city}</small>
                  </span>
                  <ChevronRight size={17} />
                </Link>
              ))
            ) : (
              <div className={styles.profileEmpty}>
                <p>Save a cinema to access its showtimes here.</p>
                <Link className="link" href="/cinemas">
                  Browse cinemas <ChevronRight size={15} />
                </Link>
              </div>
            )}
          </section>
        </div>
        <aside className={styles.profileStack}>
          <section className="panel">
            <h2>Account</h2>
            <button className={styles.profileItem} onClick={changeCity}>
              <MapPin />
              Current city<span className="ml-auto">{city}</span>
              <ChevronRight size={16} />
            </button>
            {me.role !== "CUSTOMER" && (
              <Link
                className={styles.profileItem}
                href={me.role === "ADMIN" ? "/admin" : "/owner"}
              >
                <Clapperboard />
                {me.role === "ADMIN" ? "Admin dashboard" : "Cinema desk"}
                <ChevronRight className="ml-auto" />
              </Link>
            )}
            <button
              className={styles.profileItem}
              disabled={busy}
              onClick={() => signout()}
            >
              <LogOut />
              Sign out
            </button>
          </section>
          <section className="panel">
            <h2>
              <ShieldCheck />
              Security
            </h2>
            <p className="my-4">
              Sign out on every device, including this one. Your tickets and
              saved movies will stay in your account.
            </p>
            {confirm ? (
              <div className="row flex-wrap">
                <button
                  className="primary"
                  disabled={busy}
                  onClick={() => signout(true)}
                >
                  Confirm sign out
                </button>
                <button
                  className="link"
                  disabled={busy}
                  onClick={() => ask(false)}
                >
                  Cancel
                </button>
              </div>
            ) : (
              <button className="btn w-full" onClick={() => ask(true)}>
                Sign out of all devices
              </button>
            )}
          </section>
        </aside>
      </div>
    </div>
  );
}
