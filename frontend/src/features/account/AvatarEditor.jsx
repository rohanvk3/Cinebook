"use client";
import { useRef, useState } from "react";
import { Upload, X } from "lucide-react";
import { Action } from "@/components/ui/Progress";
import { useApp } from "@/providers/AppContext";
import { authApi } from "@/services/auth";
import Avatar, { collections, presets } from "./Avatar";
import s from "./Avatar.module.css";

async function cropPhoto(file) {
  if (
    !["image/jpeg", "image/png", "image/webp"].includes(file.type) ||
    file.size > 8 * 1024 * 1024
  )
    throw Error("Choose a JPG, PNG or WebP photo up to 8 MB.");
  const bitmap = await createImageBitmap(file).catch(() => {
    throw Error("Couldn’t open this photo. Try a different image.");
  });
  try {
    const side = Math.min(bitmap.width, bitmap.height);
    const canvas = document.createElement("canvas");
    canvas.width = canvas.height = 192;
    const ctx = canvas.getContext("2d");
    ctx.fillStyle = "#eee9ff";
    ctx.fillRect(0, 0, 192, 192);
    ctx.drawImage(
      bitmap,
      (bitmap.width - side) / 2,
      (bitmap.height - side) / 2,
      side,
      side,
      0,
      0,
      192,
      192,
    );
    return canvas.toDataURL("image/jpeg", 0.84);
  } finally {
    bitmap.close();
  }
}

export default function AvatarEditor({ initials, close }) {
  const { me, user, run, busy, notify } = useApp();
  const [draft, setDraft] = useState(me.avatar || "");
  const [group, setGroup] = useState(
    () =>
      Object.keys(collections).find((key) =>
        collections[key].some((p) => p.id === me.avatar),
      ) || "Characters",
  );
  const selected = presets.find((p) => p.id === draft);
  const file = useRef(null);
  const current = me.avatar || "";
  function save() {
    run("saveAvatar", async () => {
      user(await authApi.updateAvatar(draft));
      close();
      notify(draft ? "Avatar updated" : "Avatar removed");
    });
  }
  return (
    <section className={"panel " + s.panel} aria-label="Choose your avatar">
      <div className={s.heading}>
        <div className="row">
          <div className={s.preview} aria-label="Avatar preview">
            <Avatar value={draft} initials={initials} />
          </div>
          <div>
            <h2>Choose your avatar</h2>
            <p aria-live="polite">
              {selected?.label || (draft ? "Your photo" : "Your initials")}
            </p>
          </div>
        </div>
        <button
          className="round"
          aria-label="Close avatar editor"
          disabled={busy}
          onClick={close}
        >
          <X size={17} />
        </button>
      </div>
      <div className={s.groups} role="group" aria-label="Avatar collection">
        {Object.keys(collections).map((key) => (
          <button
            key={key}
            aria-pressed={group === key}
            onClick={() => setGroup(key)}
          >
            {key}
          </button>
        ))}
      </div>
      <div className={s.presets} role="group" aria-label={group}>
        {collections[group].map(({ id, label }) => (
          <button
            key={id}
            disabled={busy}
            aria-label={label}
            aria-pressed={draft === id}
            onClick={() => setDraft(id)}
          >
            <span className={s.portrait}>
              <Avatar value={id} />
            </span>
            {label}
          </button>
        ))}
      </div>
      <input
        hidden
        ref={file}
        type="file"
        aria-label="Choose profile photo"
        accept="image/jpeg,image/png,image/webp"
        onChange={(e) => {
          const selected = e.target.files[0];
          e.target.value = "";
          if (selected)
            run("loadAvatar", async () => setDraft(await cropPhoto(selected)));
        }}
      />
      <div className={s.actions}>
        <Action
          task="loadAvatar"
          className="btn"
          progress="Opening…"
          onClick={() => file.current.click()}
        >
          <Upload size={16} /> Upload photo
        </Action>
        {draft && (
          <button disabled={busy} className="link" onClick={() => setDraft("")}>
            Use initials
          </button>
        )}
        <Action
          task="saveAvatar"
          className="primary"
          progress="Saving…"
          disabled={draft === current}
          onClick={save}
        >
          Save avatar
        </Action>
      </div>
    </section>
  );
}
