import React, { useEffect, useState } from 'react';
import api from '../services/api';
import './AlertsPage.css';

interface Alert {
  id: number;
  mmsi: string;
  riskScore: number;
  description: string;
  status: string;
  createdAt: string;
  acknowledgedAt?: string;
}

const AlertsPage: React.FC = () => {
  const [alerts, setAlerts] = useState<Alert[]>([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('active');

  useEffect(() => {
    const fetchAlerts = async () => {
      try {
        const response = await api.get(`/alerts?status=${filter}&size=50`);
        setAlerts(response.data.content);
      } catch (error) {
        console.error('Failed to fetch alerts:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchAlerts();
  }, [filter]);

  const handleAcknowledge = async (alertId: number) => {
    try {
      await api.put(`/alerts/${alertId}/acknowledge`);
      setAlerts(alerts.map(a => 
        a.id === alertId ? { ...a, status: 'acknowledged' } : a
      ));
    } catch (error) {
      console.error('Failed to acknowledge alert:', error);
    }
  };

  if (loading) {
    return <div className="loading">Loading alerts...</div>;
  }

  return (
    <div className="alerts-page">
      <div className="alerts-header">
        <h1>Alerts</h1>
        <div className="filter-buttons">
          <button 
            className={filter === 'active' ? 'active' : ''}
            onClick={() => setFilter('active')}
          >
            Active
          </button>
          <button 
            className={filter === 'acknowledged' ? 'active' : ''}
            onClick={() => setFilter('acknowledged')}
          >
            Acknowledged
          </button>
        </div>
      </div>
      <div className="alerts-list">
        {alerts.map((alert) => (
          <div key={alert.id} className="alert-card">
            <div className="alert-header">
              <span className={`risk-badge risk-${getRiskLevel(alert.riskScore)}`}>
                Risk: {alert.riskScore.toFixed(0)}
              </span>
              <span className="alert-mmsi">MMSI: {alert.mmsi}</span>
            </div>
            <p className="alert-description">{alert.description}</p>
            <div className="alert-footer">
              <span className="alert-time">
                {new Date(alert.createdAt).toLocaleString()}
              </span>
              {alert.status === 'active' && (
                <button onClick={() => handleAcknowledge(alert.id)}>
                  Acknowledge
                </button>
              )}
            </div>
          </div>
        ))}
        {alerts.length === 0 && (
          <div className="no-alerts">No {filter} alerts</div>
        )}
      </div>
    </div>
  );
};

const getRiskLevel = (score: number): string => {
  if (score >= 80) return 'high';
  if (score >= 50) return 'medium';
  return 'low';
};

export default AlertsPage;
