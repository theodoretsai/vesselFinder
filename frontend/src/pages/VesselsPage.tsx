import React, { useEffect, useState } from 'react';
import api from '../services/api';
import './VesselsPage.css';

interface VesselSummary {
  mmsi: string;
  name: string;
  type: string;
  latitude: number;
  longitude: number;
  calculatedSpeed: number | null;
  calculatedCourse: number | null;
  lastSeen: string;
  shipType: number;
}

interface Vessel {
  mmsi: string;
  name: string;
  type: string;
  lastSeen: string;
  latitude: number;
  longitude: number;
  speed: number | null;
  course: number | null;
}

const VesselsPage: React.FC = () => {
  const [vessels, setVessels] = useState<Vessel[]>([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [pageSize] = useState(20);

  useEffect(() => {
    const fetchVessels = async () => {
      try {
        // Use the new summaries endpoint with calculated speed/course
        const response = await api.get<VesselSummary[]>('/vessels/summaries');
        
        // Transform summary data to vessel list format
        const vesselList: Vessel[] = response.data
          .filter(summary => summary && summary.mmsi) // Filter out invalid entries
          .map(summary => ({
            mmsi: summary.mmsi,
            name: summary.name,
            type: summary.type,
            lastSeen: summary.lastSeen,
            latitude: summary.latitude || 0,
            longitude: summary.longitude || 0,
            speed: summary.calculatedSpeed,
            course: summary.calculatedCourse
          }));

        // Sort by timestamp (most recent first)
        vesselList.sort((a, b) => 
          new Date(b.lastSeen).getTime() - new Date(a.lastSeen).getTime()
        );

        setVessels(vesselList);
      } catch (error) {
        console.error('Failed to fetch vessel summaries:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchVessels();
    
    // Refresh every 30 seconds
    const interval = setInterval(fetchVessels, 30000);
    return () => clearInterval(interval);
  }, []);

  if (loading) {
    return <div className="loading">Loading vessels...</div>;
  }

  // Client-side pagination
  const totalPages = Math.ceil(vessels.length / pageSize);
  const paginatedVessels = vessels.slice(page * pageSize, (page + 1) * pageSize);

  return (
    <div className="vessels-page">
      <h1>Vessels</h1>
      <div className="vessels-stats">
        <span>Total Active Vessels: {vessels.length}</span>
        <span className="refresh-indicator">Auto-refreshing every 30s</span>
      </div>
      <div className="vessels-table-container">
        <table className="vessels-table">
          <thead>
            <tr>
              <th>MMSI</th>
              <th>Name</th>
              <th>Type</th>
              <th>Position</th>
              <th>Speed (knots)</th>
              <th>Course (°)</th>
              <th>Last Seen</th>
            </tr>
          </thead>
          <tbody>
            {paginatedVessels.length === 0 ? (
              <tr>
                <td colSpan={7} style={{ textAlign: 'center', padding: '2rem' }}>
                  No vessels found
                </td>
              </tr>
            ) : (
              paginatedVessels.map((vessel) => (
                <tr key={vessel.mmsi}>
                  <td>{vessel.mmsi}</td>
                  <td>{vessel.name}</td>
                  <td>{vessel.type}</td>
                  <td>
                    {(vessel.latitude || 0).toFixed(4)}, {(vessel.longitude || 0).toFixed(4)}
                  </td>
                  <td>{vessel.speed !== null ? vessel.speed.toFixed(1) : 'N/A'}</td>
                  <td>{vessel.course !== null ? vessel.course.toFixed(1) : 'N/A'}</td>
                  <td>{new Date(vessel.lastSeen).toLocaleString()}</td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
      {totalPages > 1 && (
        <div className="pagination">
          <button onClick={() => setPage(p => Math.max(0, p - 1))} disabled={page === 0}>
            Previous
          </button>
          <span>Page {page + 1} of {totalPages}</span>
          <button onClick={() => setPage(p => p + 1)} disabled={page >= totalPages - 1}>
            Next
          </button>
        </div>
      )}
    </div>
  );
};

export default VesselsPage;
