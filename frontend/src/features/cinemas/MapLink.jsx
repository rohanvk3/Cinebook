import { MapPin } from "lucide-react";
export default function MapLink({ venue }) {
  // Search the listed address. Seed cinema names are fictional.
  const place = [venue.address || venue.name, venue.city, "India"]
    .filter(Boolean)
    .join(", ");
  return (
    <a
      className="row link mapLink"
      target="_blank"
      rel="noopener noreferrer"
      href={
        "https://www.google.com/maps/search/?api=1&query=" +
        encodeURIComponent(place)
      }
    >
      <MapPin size={14} />
      View address on Google Maps
    </a>
  );
}
