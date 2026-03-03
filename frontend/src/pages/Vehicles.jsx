import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';

const Vehicles = () => {
  const [vehicles, setVehicles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [filter, setFilter] = useState('');

  useEffect(() => {
    fetchVehicles();
  }, []);

  const fetchVehicles = async () => {
    try {
      setLoading(true);
      const response = await api.get('/vehicles');
      if (response.data.success) {
        setVehicles(response.data.data);
      }
    } catch (err) {
      setError('Failed to load vehicles');
    } finally {
      setLoading(false);
    }
  };

  const filteredVehicles = filter
    ? vehicles.filter(v => v.vehicleType.toLowerCase() === filter.toLowerCase())
    : vehicles;

  if (loading) {
    return <div className="text-center py-12">Loading vehicles...</div>;
  }

  return (
    <div className="max-w-7xl mx-auto px-4 py-12">
      <h1 className="text-4xl font-bold mb-8">Available Vehicles</h1>

      {error && (
        <div className="mb-4 p-4 bg-red-100 text-red-700 rounded-lg">
          {error}
        </div>
      )}

      {/* Filter */}
      <div className="mb-8">
        <select
          value={filter}
          onChange={(e) => setFilter(e.target.value)}
          className="input-field max-w-xs"
        >
          <option value="">All Types</option>
          <option value="Sedan">Sedan</option>
          <option value="SUV">SUV</option>
          <option value="Hatchback">Hatchback</option>
        </select>
      </div>

      {filteredVehicles.length === 0 ? (
        <div className="text-center text-gray-500 py-12">
          No vehicles found
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {filteredVehicles.map(vehicle => (
            <Link
              key={vehicle.id}
              to={`/vehicle/${vehicle.id}`}
              className="card hover:shadow-lg transition-shadow cursor-pointer"
            >
              <div className="mb-4">
                {vehicle.imageUrl ? (
                  <img
                    src={vehicle.imageUrl}
                    alt={vehicle.name}
                    className="w-full h-40 object-cover rounded"
                  />
                ) : (
                  <div className="w-full h-40 bg-gray-300 rounded flex items-center justify-center text-3xl">
                    🚗
                  </div>
                )}
              </div>
              <h3 className="text-xl font-bold mb-2">{vehicle.name}</h3>
              <p className="text-gray-600 mb-2">{vehicle.model} • {vehicle.vehicleType}</p>
              <div className="grid grid-cols-2 gap-2 mb-4 text-sm text-gray-600">
                <p>Fuel: {vehicle.fuelType}</p>
                <p>Transmission: {vehicle.transmission}</p>
                <p>Capacity: {vehicle.capacity} seats</p>
                <p>Mileage: {vehicle.mileage} km</p>
              </div>
              <div className="flex justify-between items-center">
                <span className="text-2xl font-bold text-blue-600">
                  ₹{vehicle.dailyRate}/day
                </span>
                <span className={`px-3 py-1 rounded text-white text-sm font-medium ${
                  vehicle.status === 'AVAILABLE' ? 'bg-green-600' : 'bg-red-600'
                }`}>
                  {vehicle.status}
                </span>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
};

export default Vehicles;
