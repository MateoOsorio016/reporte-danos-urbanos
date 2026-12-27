import { useEffect, useMemo } from 'react';
import { divIcon, type LatLngTuple } from 'leaflet';
import { MapContainer, Marker, TileLayer, useMap } from 'react-leaflet';
import { STATUS_COLORS, categoryLabel, type Categoria, type Report, type Status } from '../domain/report';

const DEFAULT_CENTER: LatLngTuple = [4.57, -74.3];
const DEFAULT_ZOOM = 6;
const REPORT_ZOOM = 15;

const pinFor = (status: Status, activo: boolean) => {
  const size = activo ? 32 : 22;
  return divIcon({
    className: activo ? 'pin pin-activo' : 'pin',
    html: `<span style="background:${STATUS_COLORS[status]}"></span>`,
    iconSize: [size, size],
    iconAnchor: [size / 2, size / 2],
  });
};

interface Props {
  reports: Report[];
  categorias: Categoria[];
  selected?: Report;
  onSelect: (id: number) => void;
}

function AjustarVista({ puntos, selected }: { puntos: LatLngTuple[]; selected?: Report }) {
  const map = useMap();

  useEffect(() => {
    if (puntos.length === 1) {
      map.setView(puntos[0], REPORT_ZOOM);
    } else if (puntos.length > 1) {
      map.fitBounds(puntos, { padding: [40, 40], maxZoom: REPORT_ZOOM });
    }
  }, [map, puntos]);

  useEffect(() => {
    if (selected && Number.isFinite(selected.latitude) && Number.isFinite(selected.longitude)) {
      map.setView([selected.latitude, selected.longitude], Math.max(map.getZoom(), REPORT_ZOOM));
    }
  }, [map, selected]);

  return null;
}

export function ReportMap({ reports, categorias, selected, onSelect }: Props) {
  const located = reports.filter((r) => Number.isFinite(r.latitude) && Number.isFinite(r.longitude));
  const clave = located.map((r) => `${r.id}:${r.latitude}:${r.longitude}`).join('|');
  const puntos = useMemo<LatLngTuple[]>(
    () =>
      clave
        ? clave.split('|').map((punto) => {
            const [, lat, lng] = punto.split(':').map(Number);
            return [lat, lng];
          })
        : [],
    [clave],
  );
  return (
    <MapContainer center={DEFAULT_CENTER} zoom={DEFAULT_ZOOM} className="map">
      <AjustarVista puntos={puntos} selected={selected} />
      <TileLayer
        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
        url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
      />
      {located.map((report) => (
        <Marker
          key={`${report.id}-${report.status}-${report.id === selected?.id}`}
          position={[report.latitude, report.longitude]}
          icon={pinFor(report.status, report.id === selected?.id)}
          zIndexOffset={report.id === selected?.id ? 1000 : 0}
          title={`${categoryLabel(report, categorias)} #${report.id}`}
          eventHandlers={{ click: () => onSelect(report.id) }}
        />
      ))}
    </MapContainer>
  );
}
