export const seatKinds = {
  1: "Seat",
  0: "Gap",
  W: "Wheelchair space",
  C: "Companion seat",
};

export function kindAt(layout, label) {
  if (typeof label !== "string" || !/^[A-H]([1-9]|1[0-4])$/.test(label)) return;
  return layout.split("/")[label.charCodeAt(0) - 65]?.[
    Number(label.slice(1)) - 1
  ];
}

export function accessiblePair(layout, taken) {
  for (const [i, row] of layout.split("/").entries()) {
    for (let j = 0; j < row.length - 1; j++) {
      if (
        aisleAfter(row.length, j + 1) ||
        !["WC", "CW"].includes(row.slice(j, j + 2))
      )
        continue;
      const labels = [j + 1, j + 2].map((n) => "ABCDEFGH"[i] + n);
      if (labels.every((label) => !taken[label])) return labels;
    }
  }
  return [];
}

// Aisles are placed symmetrically. Suggestions never cross a gap or unavailable seat.
export function aisleAfter(length, n) {
  if (length <= 5) return false;
  if (length < 9) return n === Math.floor(length / 2);
  const side = Math.floor(length / 3);
  return n === side || n === length - side;
}

export function bestGroup(layout, taken, count, rows) {
  const candidates = [];
  layout.split("/").forEach((row, index) => {
    const letter = "ABCDEFGH"[index];
    if (!rows.includes(letter)) return;
    let group = [];
    for (let n = 1; n <= row.length; n++) {
      const label = letter + n;
      if (row[n - 1] !== "1" || taken[label]) group = [];
      else {
        group.push(label);
        if (group.length >= count)
          candidates.push({
            labels: group.slice(-count),
            distance:
              Math.abs(n - (count - 1) / 2 - (row.length + 1) / 2) +
              Math.abs(index - 3.5) * 0.65,
          });
      }
      if (aisleAfter(row.length, n)) group = [];
    }
  });
  candidates.sort((a, b) => a.distance - b.distance);
  return candidates[0]?.labels || [];
}
