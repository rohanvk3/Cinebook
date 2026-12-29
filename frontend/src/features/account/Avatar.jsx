import {
  Camera,
  Clapperboard,
  Ghost,
  Headphones,
  Orbit,
  Popcorn,
} from "lucide-react";
import s from "./Avatar.module.css";

// Each sheet contains nine square illustrations in reading order.
function collection(sheet, entries) {
  return entries.map(([id, label], index) => ({
    id,
    label,
    sheet,
    position: (index % 3) * 50 + "% " + Math.floor(index / 3) * 50 + "%",
  }));
}

const characters = collection("/movie-characters.webp", [
  ["sherlock", "Sherlock Holmes"],
  ["dracula", "Dracula"],
  ["king-kong", "King Kong"],
  ["alice", "Alice"],
  ["cheshire-cat", "Cheshire Cat"],
  ["mad-hatter", "Mad Hatter"],
  ["hanuman", "Hanuman"],
  ["robin-hood", "Robin Hood"],
  ["cleopatra", "Cleopatra"],
]);
const icons = collection("/movie-icons.webp", [
  ["spider-man", "Spider-Man"],
  ["batman", "Batman"],
  ["iron-man", "Iron Man"],
  ["krrish", "Krrish"],
  ["baahubali", "Baahubali"],
  ["pushpa", "Pushpa Raj"],
  ["hermione", "Hermione"],
  ["wonder-woman", "Wonder Woman"],
  ["jack-sparrow", "Jack Sparrow"],
]);
const basics = [
  { id: "popcorn", label: "Popcorn", icon: Popcorn, color: "#b33958" },
  { id: "film", label: "Clapperboard", icon: Clapperboard, color: "#6040ce" },
  { id: "planet", label: "Planet", icon: Orbit, color: "#285ec1" },
  { id: "ghost", label: "Ghost", icon: Ghost, color: "#00736b" },
  { id: "headphones", label: "Headphones", icon: Headphones, color: "#a23986" },
  { id: "camera", label: "Camera", icon: Camera, color: "#ac530b" },
];

export const collections = {
  Characters: characters,
  "Movie icons": icons,
  Basics: basics,
};
export const presets = Object.values(collections).flat();

export default function Avatar({ value, initials }) {
  if (value?.startsWith("data:image/jpeg;base64,")) {
    return <img className={s.face} src={value} alt="" />;
  }
  const preset = presets.find((p) => p.id === value);
  if (!preset) return initials;
  if (preset.sheet) {
    return (
      <span
        className={s.face}
        style={{
          backgroundImage: "url(" + preset.sheet + ")",
          backgroundSize: "300% 300%",
          backgroundPosition: preset.position,
        }}
        aria-hidden="true"
      />
    );
  }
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
