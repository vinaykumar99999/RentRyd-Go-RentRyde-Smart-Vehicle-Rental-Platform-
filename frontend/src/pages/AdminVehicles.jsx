import React, { useState, useEffect } from 'react';
import api from '../services/api';

const AdminVehicles = () => {
  const [vehicles, setVehicles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    name: '',
    model: '',
    vehicleType: 'Sedan',
    registrationNumber: '',
    dailyRate: '',
    fuelType: 'Petrol',
    transmission: 'Automatic',
    capacity: 5,
    mileage: 0,
  });

  useEffect(() => {
    fetchVehicles();
  }, []);

  const fetchVehicles = async () => {
    try {
      const response = await api.get('/vehicles');
      if (response.data.success) {
        setVehicles(response.data.data);
      }
    } catch (err) {
      alert('Failed to load vehicles');
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const response = await api.post('/vehicles', {
        ...formData,
        dailyRate: parseFloat(formData.dailyRate),
        capacity: parseInt(formData.capacity),
        mileage: parseInt(formData.mileage),
      });
      if (response.data.success) {
        setVehicles([...vehicles, response.data.data]);
        setFormData({
          name: '',
          model: '',
          vehicleType: 'Sedan',
          registrationNumber: '',
          dailyRate: '',
          fuelType: 'Petrol',
          transmission: 'Automatic',
          capacity: 5,
          mileage: 0,
        });
        setShowForm(false);
      }
    } catch (err) {
      alert('Failed to add vehicle');
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure?')) return;
    try {
      await api.delete(`/vehicles/${id}`);
      setVehicles(vehicles.filter(v => v.id !== id));
    } catch (err) {
      alert('Failed to delete vehicle');
    }
  };

  if (loading) {
    return <div className="text-center py-12">Loading vehicles...</div>;
  }

  return (
    <div className="max-w-7xl mx-auto px-4 py-12">
      <div className="flex justify-between items-center mb-8">
        <h1 className="text-4xl font-bold">Manage Vehicles</h1>
        <button
          onClick={() => setShowForm(!showForm)}
          className="btn-primary"
        >
          {showForm ? 'Cancel' : '+ Add Vehicle'}
        </button>
      </div>

      {showForm && (
        <div className="card mb-8">
          <h2 className="text-2xl font-bold mb-6">Add New Vehicle</h2>
          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
              <input
                type="text"
                name="name"
                placeholder="Vehicle Name"
                value={formData.name}
                onChange={handleChange}
                required
                className="input-field"
              />
              <input
                type="text"
                name="model"
                placeholder="Model"
                value={formData.model}
                onChange={handleChange}
                required
                className="input-field"
              />
              <input
                type="text"
                name="registrationNumber"
                placeholder="Registration Number"
                value={formData.registrationNumber}
                onChange={handleChange}
                required
                className="input-field"
              />
              <input
                type="number"
                name="dailyRate"
                placeholder="Daily Rate"
                value={formData.dailyRate}
                onChange={handleChange}
                required
                className="input-field"
              />
              <select
                name="vehicleType"
                value={formData.vehicleType}
                onChange={handleChange}
                className="input-field"
              >
                <option>Sedan</option>
                <option>SUV</option>
                <option>Hatchback</option>
              </select>
              <select
                name="fuelType"
                value={formData.fuelType}
                onChange={handleChange}
                className="input-field"
              >
                <option>Petrol</option>
                <option>Diesel</option>
              </select>
              <select
                name="transmission"
                value={formData.transmission}
                onChange={handleChange}
                className="input-field"
              >
                <option>Automatic</option>
                <option>Manual</option>
              </select>
              <input
                type="number"
                name="capacity"
                placeholder="Capacity"
                value={formData.capacity}
                onChange={handleChange}
                className="input-field"
              />
            </div>
            <button type="submit" className="btn-primary w-full">
              Add Vehicle
            </button>
          </form>
        </div>
      )}

      <div className="overflow-x-auto">
        <table className="w-full">
          <thead>
            <tr className="bg-gray-100 border-b">
              <th className="px-4 py-2 text-left">Name</th>
              <th className="px-4 py-2 text-left">Model</th>
              <th className="px-4 py-2 text-left">Type</th>
              <th className="px-4 py-2 text-left">Daily Rate</th>
              <th className="px-4 py-2 text-left">Status</th>
              <th className="px-4 py-2 text-left">Actions</th>
            </tr>
          </thead>
          <tbody>
            {vehicles.map(vehicle => (
              <tr key={vehicle.id} className="border-b hover:bg-gray-50">
                <td className="px-4 py-2">{vehicle.name}</td>
                <td className="px-4 py-2">{vehicle.model}</td>
                <td className="px-4 py-2">{vehicle.vehicleType}</td>
                <td className="px-4 py-2">₹{vehicle.dailyRate}</td>
                <td className="px-4 py-2">
                  <span className={`px-2 py-1 rounded text-white text-xs font-medium ${
                    vehicle.status === 'AVAILABLE' ? 'bg-green-600' : 'bg-red-600'
                  }`}>
                    {vehicle.status}
                  </span>
                </td>
                <td className="px-4 py-2">
                  <button
                    onClick={() => handleDelete(vehicle.id)}
                    className="text-red-600 hover:text-red-800 font-medium text-sm"
                  >
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default AdminVehicles;
