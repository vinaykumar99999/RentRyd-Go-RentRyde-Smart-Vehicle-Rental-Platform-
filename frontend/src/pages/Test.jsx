import React, { useState, useEffect } from 'react';
import api from '../services/api';

const Test = () => {
  const [backendStatus, setBackendStatus] = useState('checking...');
  const [error, setError] = useState('');

  useEffect(() => {
    testBackend();
  }, []);

  const testBackend = async () => {
    try {
      console.log('[v0] Testing backend connection to http://localhost:8080/health');
      const response = await api.get('/health');
      console.log('[v0] Backend response:', response.data);
      setBackendStatus('CONNECTED - Backend is running!');
    } catch (err) {
      console.error('[v0] Backend error:', err.message);
      setError('Cannot connect to backend. Make sure it is running on http://localhost:8080');
      setBackendStatus('DISCONNECTED');
    }
  };

  return (
    <div style={{ padding: '20px', fontFamily: 'Arial' }}>
      <h1>Vehicle Rental System - Test Page</h1>
      
      <div style={{ 
        marginTop: '20px', 
        padding: '20px', 
        border: '1px solid #ccc',
        backgroundColor: '#f5f5f5'
      }}>
        <h2>System Status</h2>
        <p><strong>Frontend:</strong> ✓ Running</p>
        <p><strong>Backend:</strong> <span style={{ 
          color: backendStatus.includes('CONNECTED') ? 'green' : 'red' 
        }}>{backendStatus}</span></p>
        
        {error && (
          <div style={{ 
            marginTop: '20px', 
            padding: '10px', 
            backgroundColor: '#ffcccc',
            border: '1px solid red',
            color: 'red'
          }}>
            <strong>Error:</strong> {error}
            <p style={{ marginTop: '10px' }}>
              To fix:
              <ol>
                <li>Make sure MySQL is running</li>
                <li>Run: <code>mvn spring-boot:run</code> in the backend folder</li>
                <li>Wait for the message "Started VehicleRentalApplication"</li>
                <li>Then refresh this page</li>
              </ol>
            </p>
          </div>
        )}
      </div>

      <div style={{ marginTop: '20px', padding: '20px', border: '1px solid #ccc' }}>
        <h2>Next Steps</h2>
        <ul>
          <li><a href="/">Go to Home</a></li>
          <li><a href="/login">Go to Login</a></li>
          <li><a href="/register">Go to Register</a></li>
          <li><a href="/vehicles">Browse Vehicles (no login needed)</a></li>
        </ul>
      </div>

      <button 
        onClick={testBackend}
        style={{
          marginTop: '20px',
          padding: '10px 20px',
          backgroundColor: '#007bff',
          color: 'white',
          border: 'none',
          cursor: 'pointer',
          borderRadius: '4px'
        }}
      >
        Retry Connection
      </button>
    </div>
  );
};

export default Test;
