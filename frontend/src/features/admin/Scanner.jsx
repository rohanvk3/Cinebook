"use client";
import { Camera, ImagePlus } from "lucide-react";
import { useRef, useEffect, useState } from "react";
import { Spinner } from "@/components/ui/Progress";

// Keep raw frames in the browser. Only a validated booking ID leaves the device.
export const validTicket = (value) =>
  /^[a-f\d]{8}-(?:[a-f\d]{4}-){3}[a-f\d]{12}$/i.test(value);
async function readFrame(frame, canvas) {
  const { default: decode } = await import("jsqr");
  const width = frame.videoWidth || frame.width,
    height = frame.videoHeight || frame.height;
  if (!width || !height) return null;
  const scale = Math.min(1, 1250 / Math.max(width, height));
  canvas.width = Math.round(width * scale);
  canvas.height = Math.round(height * scale);
  const ctx = canvas.getContext("2d", { willReadFrequently: true });
  ctx.drawImage(frame, 0, 0, canvas.width, canvas.height);
  const { data } = ctx.getImageData(0, 0, canvas.width, canvas.height);
  return decode(data, canvas.width, canvas.height)?.data?.trim();
}
export default function Scanner({ accept, busy, clear }) {
  const video = useRef(null),
    upload = useRef(null);
  const [on, start] = useState(false),
    [status, say] = useState(""),
    [reading, read] = useState(false);
  const latest = useRef(accept);
  latest.current = accept;
  useEffect(() => {
    if (!on) return;
    let stream,
      timeout,
      closed = false;
    const canvas = document.createElement("canvas");
    const stop = () => stream?.getTracks().forEach((t) => t.stop());
    async function poll() {
      if (closed) return;
      try {
        const value = await readFrame(video.current, canvas);
        if (closed) return;
        if (value && validTicket(value)) {
          start(false);
          stop();
          say("");
          latest.current(value);
          return;
        }
        if (value) say("This QR is not a CineBook booking ID.");
        timeout = setTimeout(poll, 190);
      } catch {
        if (!closed) {
          start(false);
          say("Couldn't read the camera. Try a QR image or enter the ID.");
        }
      }
    }
    async function connect() {
      try {
        stream = await navigator.mediaDevices.getUserMedia({
          video: { facingMode: { ideal: "environment" } },
          audio: false,
        });
        if (closed) {
          stop();
          return;
        }
        video.current.srcObject = stream;
        await video.current.play();
        if (!closed) poll();
      } catch {
        if (!closed) {
          start(false);
          say(
            "Camera unavailable. Allow camera access on localhost or HTTPS, or select a QR image.",
          );
        }
      }
    }
    function hide() {
      if (document.hidden) start(false);
    }
    document.addEventListener("visibilitychange", hide);
    connect();
    return () => {
      closed = true;
      stop();
      clearTimeout(timeout);
      document.removeEventListener("visibilitychange", hide);
    };
  }, [on]);
  async function inspectFile(e) {
    const file = e.target.files?.[0];
    e.target.value = "";
    if (!file) return;
    clear();
    start(false);
    say("");
    read(true);
    let image;
    try {
      if (file.size > 10 * 1024 * 1024) throw Error();
      image = await createImageBitmap(file);
      const value = await readFrame(image, document.createElement("canvas"));
      if (validTicket(value)) accept(value);
      else say("No CineBook code found. Choose a clear QR image.");
    } catch {
      say("Choose a valid PNG or JPEG under 10 MB.");
    } finally {
      image?.close();
      read(false);
    }
  }
  return (
    <>
      <div className="row flex-wrap my-4">
        <button
          className="primary"
          disabled={reading || busy}
          onClick={() => {
            say("");
            clear();
            start(!on);
          }}
        >
          <Camera size={17} />
          {on ? "Stop camera" : "Scan with camera"}
        </button>
        <button
          className="btn"
          disabled={reading || busy || on}
          onClick={() => upload.current.click()}
        >
          {reading ? (
            <Spinner label="Reading…" />
          ) : (
            <>
              <ImagePlus size={17} />
              Read QR image
            </>
          )}
        </button>
        <input
          ref={upload}
          aria-label="Ticket QR image"
          type="file"
          accept="image/jpeg,image/png,image/webp"
          hidden
          onChange={inspectFile}
        />
      </div>
      {on && (
        <div className="cameraBox">
          <video ref={video} playsInline muted />
          <span />
        </div>
      )}
      {status && (
        <p role="alert" className="red">
          {status}
        </p>
      )}
    </>
  );
}
