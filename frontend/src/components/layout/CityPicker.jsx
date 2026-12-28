import { usePathname, useRouter } from "next/navigation";
import { useApp } from "@/providers/AppContext";
import { Search } from "@/components/ui/Search";
import { Check, MapPin } from "lucide-react";
import { useState } from "react";

export default function CityPicker() {
  const { city, cities, open, setCity } = useApp();
  const path = usePathname(),
    router = useRouter();
  const [query, setQuery] = useState("");
  const matches = (city) =>
    city.toLowerCase().includes(query.trim().toLowerCase());
  return (
    <>
      <h2>Choose your city</h2>
      <Search value={query} onChange={setQuery} placeholder="Search cities" />
      <div className="citygrid">
        {cities.filter(matches).map((c) => (
          <button
            className={c === city ? "selected" : ""}
            key={c}
            onClick={() => {
              localStorage.city = c;
              setCity(c);
              open("");
              if (path.startsWith("/cinemas/") || path.startsWith("/seats/"))
                router.push("/");
            }}
          >
            <MapPin size={16} />
            {c}
            {city === c && <Check size={15} />}
          </button>
        ))}
      </div>
      {!cities.some(matches) && <p>No matching city.</p>}
    </>
  );
}
