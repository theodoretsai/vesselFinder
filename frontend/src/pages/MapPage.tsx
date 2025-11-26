import React, { useEffect, useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup, Tooltip } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import api from '../services/api';
import './MapPage.css';

interface VesselPosition {
  mmsi: string;
  latitude: number;
  longitude: number;
  speed: number;
  course: number;
  timestamp: string;
  vesselName: string;
  shipType: number;
}

// Create custom icons for different vessel types
const createVesselIcon = (type: string, highPriority: boolean = false) => {
  const getIconConfig = (vesselType: string) => {
    switch (vesselType?.toLowerCase()) {
      case 'cargo':
        return { symbol: '📦', color: '#3498db' };
      case 'tanker':
        return { symbol: '🛢️', color: '#e74c3c' };
      case 'container':
        return { symbol: '🚢', color: '#9b59b6' };
      case 'passenger':
        return { symbol: '🛳️', color: '#2ecc71' };
      case 'fishing':
        return { symbol: '🎣', color: '#f39c12' };
      case 'patrol':
        return { symbol: '🚨', color: '#e67e22' };
      default:
        return { symbol: '⚓', color: '#95a5a6' };
    }
  };

  const { symbol, color } = getIconConfig(type);
  const borderColor = highPriority ? '#ff0000' : color;
  const borderWidth = highPriority ? '3px' : '2px';

  return L.divIcon({
    html: `
      <div style="
        font-size: 24px;
        text-align: center;
        background: white;
        border: ${borderWidth} solid ${borderColor};
        border-radius: 50%;
        width: 36px;
        height: 36px;
        display: flex;
        align-items: center;
        justify-content: center;
        box-shadow: 0 2px 5px rgba(0,0,0,0.3);
      ">
        ${symbol}
      </div>
    `,
    className: 'vessel-icon',
    iconSize: [36, 36],
    iconAnchor: [18, 18],
    popupAnchor: [0, -18]
  });
};

const MapPage: React.FC = () => {
  const [vessels, setVessels] = useState<VesselPosition[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchVessels = async () => {
      try {
        const response = await api.get('/vessels/positions');
        setVessels(response.data.filter((v: VesselPosition) => 
          v.latitude && v.longitude
        ));
      } catch (error) {
        console.error('Failed to fetch vessels:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchVessels();
    const interval = setInterval(fetchVessels, 1000); // Refresh every 1 second
    return () => clearInterval(interval);
  }, []);

  if (loading) {
    return <div className="loading">Loading map...</div>;
  }

  // Helper function to get vessel type name from ship type code
  const getVesselTypeName = (shipType: number): string => {
    if (shipType >= 30 && shipType <= 39) return 'fishing';
    if (shipType >= 60 && shipType <= 69) return 'passenger';
    if (shipType >= 70 && shipType <= 79) return 'cargo';
    if (shipType >= 80 && shipType <= 89) return 'tanker';
    return 'other';
  };

  return (
    <div className="map-page">
      <MapContainer
        center={[10.0, 110.0]}
        zoom={4}
        style={{ height: '100%', width: '100%' }}
      >
        <TileLayer
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
        />
        {vessels.map((vessel) => (
          <Marker
            key={vessel.mmsi}
            position={[vessel.latitude, vessel.longitude]}
            icon={createVesselIcon(getVesselTypeName(vessel.shipType), false)}
          >
            <Tooltip permanent direction="top" offset={[0, -20]}>
              <span style={{ fontWeight: 'bold', fontSize: '12px' }}>
                {vessel.vesselName || vessel.mmsi}
              </span>
            </Tooltip>
            <Popup>
              <div>
                <strong>{vessel.vesselName || vessel.mmsi}</strong>
                <br />
                MMSI: {vessel.mmsi}
                <br />
                Type: {getVesselTypeName(vessel.shipType)} ({vessel.shipType})
                <br />
                Speed: {vessel.speed.toFixed(1)} knots
                <br />
                Course: {vessel.course.toFixed(1)}°
                <br />
                Position: {vessel.latitude.toFixed(4)}, {vessel.longitude.toFixed(4)}
                <br />
                Last Update: {new Date(vessel.timestamp).toLocaleString()}
              </div>
            </Popup>
          </Marker>
        ))}
      </MapContainer>
      {vessels.length > 0 && (
        <div className="vessel-count">
          Tracking {vessels.length} vessels
        </div>
      )}
    </div>
  );
};

export default MapPage;
