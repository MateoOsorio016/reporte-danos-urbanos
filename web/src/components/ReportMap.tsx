import { divIcon } from 'leaflet';
import { MapContainer, Marker, TileLayer } from 'react-leaflet';
import { STATUS_COLORS, categoryLabel, type Categoria, type Report, type Status } from '../domain/report';

const DEFAULT_CENTER: [number, number] = [4.65, -74.07]; // Bogotá; ajustar a la ciudad del proyecto

const pinFor = (status: Status) =>
  divIcon({
    className: 'pin',
    html: `<span style="background:${STATUS_COLORS[status]}"></span>`,
    iconSize: [22, 22],
    iconAnchor: [11, 11],
  });

interface Props {
  reports: Report[];
  categorias: Categoria[];
  onSelect: (id: number) => void;
}

export function ReportMap({ reports, categorias, onSelect }: Props) {
  const located = reports.filter((r) => Number.isFinite(r.latitude) && Number.isFinite(r.longitude));
  return (
    <MapContainer center={DEFAULT_CENTER} zoom={12} className="map">
      <TileLayer
        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
        url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
      />
      {located.map((report) => (
        <Marker
          key={`${report.id}-${report.status}`}
          position={[report.latitude, report.longitude]}
          icon={pinFor(report.status)}
          title={`${categoryLabel(report, categorias)} #${report.id}`}
          eventHandlers={{ click: () => onSelect(report.id) }}
        />
      ))}
    </MapContainer>
  );
}
