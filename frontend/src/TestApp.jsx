import React, { useState, useEffect } from 'react';

export default function TestApp() {
  const [status, setStatus] = useState('Testing...');
  const [data, setData] = useState(null);

  useEffect(() => {
    testBackend();
  }, []);

  const testBackend = async () => {
    try {
      console.log('[v0] Testing backend at http://localhost:8080/vehicles');
      const response = await fetch('http://localhost:8080/vehicles');
      console.log('[v0] Response status:', response.status);
      const json = await response.json();
      console.log('[v0] Response data:', json);
      
      if (json.success) {
        setStatus('Backend is working! ✓');
        setData(json.data);
      } else {
        setStatus('Backend response error: ' + json.message);
      }
    } catch (error) {
      console.error('[v0] Error:', error);
      setStatus('Backend error: ' + error.message);
    }
  };

  return (
    <div style={{ padding: '20px', fontFamily: 'Arial' }}>
      <h1>Vehicle Rental System - Test</h1>
      <div style={{ 
        padding: '20px', 
        backgroundColor: '#f0f0f0', 
        borderRadius: '5px',
        marginBottom: '20px'
      }}>
        <h2>Backend Status</h2>
        <p><strong>{status}</strong></p>
      </div>

      {data && (
        <div>
          <h2>Vehicles Loaded: {data.length}</h2>
          <ul>
            {data.map(v => (
              <li key={v.id}>{v.name} - {v.vehicleType}</li>
            ))}
          </ul>
        </div>
      )}

      <button 
        onClick={testBackend}
        style={{
          padding: '10px 20px',
          backgroundColor: '#0066cc',
          color: 'white',
          border: 'none',
          borderRadius: '5px',
          cursor: 'pointer'
        }}
      >
        Retry Connection
      </button>
    </div>
  );
}
