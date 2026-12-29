import {
  Camera,
  Clapperboard,
  Ghost,
  Headphones,
  Orbit,
  Popcorn,
} from "lucide-react";
import s from "./Avatar.module.css";

export const presets = [
  { id: "popcorn", label: "Popcorn", icon: Popcorn, color: "#b33958" },
  { id: "film", label: "Clapperboard", icon: Clapperboard, color: "#6040ce" },
  { id: "planet", label: "Planet", icon: Orbit, color: "#285ec1" },
  { id: "ghost", label: "Ghost", icon: Ghost, color: "#00736b" },
  { id: "headphones", label: "Headphones", icon: Headphones, color: "#a23986" },
  { id: "camera", label: "Camera", icon: Camera, color: "#ac530b" },
];

export default function Avatar({ value, initials }) {
  if (value?.startsWith("data:image/jpeg;base64,")) {
    return <img className={s.face} src={value} alt="" />;
  }
  const preset = presets.find((p) => p.id === value);
  if (!preset) return initials;
  const Icon = preset.icon;
  return (
    <span
      className={s.face}
      style={{ backgroundColor: preset.color }}
      aria-hidden="true"
    >
      <Icon size="55%" strokeWidth={1.8} />
    </span>
  );
}
