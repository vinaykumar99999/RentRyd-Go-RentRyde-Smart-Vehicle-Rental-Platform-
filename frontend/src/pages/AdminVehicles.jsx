import React, { useState, useEffect, useRef } from 'react';
import api, { imageApi, vehicleApi, notificationApi } from '../services/api';

const AdminVehicles = () => {
  const [vehicles, setVehicles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingVehicle, setEditingVehicle] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [uploadProgress, setUploadProgress] = useState(0);
  const fileInputRef = useRef(null);
  const editFileInputRef = useRef(null);
  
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
    imageUrl: '',
    status: 'AVAILABLE',
  });

  const [editFormData, setEditFormData] = useState({
    name: '',
    model: '',
    vehicleType: 'Sedan',
    registrationNumber: '',
    dailyRate: '',
    fuelType: 'Petrol',
    transmission: 'Automatic',
    capacity: 5,
    mileage: 0,
    imageUrl: '',
    status: 'AVAILABLE',
  });

  const [updatingStatus, setUpdatingStatus] = useState(null);

  const [migrating, setMigrating] = useState(false);

  useEffect(() => {
    fetchVehicles();
  }, []);

  const fetchVehicles = async () => {
    try {
      const response = await api.get('/vehicles/my-vehicles');
      if (response.data.success) {
        const vehiclesWithUrlFix = response.data.data.map(vehicle => ({
          ...vehicle,
          imageUrl: vehicle.imageUrl?.startsWith('/uploads/') 
            ? `${import.meta.env.VITE_API_URL || 'http://localhost:8080'}${vehicle.imageUrl}`
            : vehicle.imageUrl
        }));
        setVehicles(vehiclesWithUrlFix);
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

  const handleEditChange = (e) => {
    const { name, value } = e.target;
    setEditFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  // Handle file upload
  const handleImageUpload = async (e, isEdit = false) => {
    const file = e.target.files[0];
    if (!file) return;

    // Validate file type
    if (!file.type.startsWith('image/')) {
      alert('Please select an image file');
      return;
    }

    // Validate file size (max 5MB)
    if (file.size > 5 * 1024 * 1024) {
      alert('File size must be less than 5MB');
      return;
    }

    setUploading(true);
    setUploadProgress(0);

    try {
      const response = await api.uploadFile('/api/upload/image', file, (progressEvent) => {
        const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total);
        setUploadProgress(percentCompleted);
      });
      
      if (response.data.success) {
        const imageUrl = response.data.data;
        // Prepend API base URL to make the image displayable
        const fullImageUrl = imageUrl.startsWith('/uploads/') 
          ? `${import.meta.env.VITE_API_URL || 'http://localhost:8080'}${imageUrl}`
          : imageUrl;
        console.log('Uploaded image URL:', fullImageUrl);
        if (isEdit) {
          setEditFormData(prev => ({ ...prev, imageUrl: fullImageUrl }));
        } else {
          setFormData(prev => ({ ...prev, imageUrl: fullImageUrl }));
        }
        // Show success without blocking UI
        setTimeout(() => alert('Image uploaded successfully!'), 100);
      } else {
        alert('Failed to upload: ' + (response.data.message || 'Unknown error'));
      }
    } catch (err) {
      console.error('Upload error:', err);
      alert('Failed to upload image. Please try again. Error: ' + err.message);
    } finally {
      setUploading(false);
      setUploadProgress(0);
    }
  };

  // Trigger file input click
  const triggerFileInput = (isEdit = false) => {
    if (isEdit && editFileInputRef.current) {
      editFileInputRef.current.click();
    } else if (fileInputRef.current) {
      fileInputRef.current.click();
    }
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
          imageUrl: '',
          status: 'AVAILABLE',
        });
        setShowForm(false);
      }
    } catch (err) {
      alert('Failed to add vehicle');
    }
  };

  const handleEdit = (vehicle) => {
    setEditingVehicle(vehicle);
    setEditFormData({
      name: vehicle.name || '',
      model: vehicle.model || '',
      vehicleType: vehicle.vehicleType || 'Sedan',
      registrationNumber: vehicle.registrationNumber || '',
      dailyRate: vehicle.dailyRate || '',
      fuelType: vehicle.fuelType || 'Petrol',
      transmission: vehicle.transmission || 'Automatic',
      capacity: vehicle.capacity || 5,
      mileage: vehicle.mileage || 0,
      imageUrl: vehicle.imageUrl || '',
      status: vehicle.status || 'AVAILABLE',
    });
  };

  const handleUpdate = async (e) => {
    e.preventDefault();
    try {
      const response = await api.put(`/vehicles/${editingVehicle.id}`, {
        name: editFormData.name,
        model: editFormData.model,
        vehicleType: editFormData.vehicleType,
        registrationNumber: editFormData.registrationNumber,
        dailyRate: parseFloat(editFormData.dailyRate),
        fuelType: editFormData.fuelType,
        transmission: editFormData.transmission,
        capacity: parseInt(editFormData.capacity),
        mileage: parseInt(editFormData.mileage),
        imageUrl: editFormData.imageUrl,
        status: editFormData.status,
      });
      if (response.data.success) {
        setVehicles(vehicles.map(v => 
          v.id === editingVehicle.id ? response.data.data : v
        ));
        setEditingVehicle(null);
      }
    } catch (err) {
      alert('Failed to update vehicle');
    }
  };

  const handleDelete = async (id) => {
    const vehicle = vehicles.find(v => v.id === id);
    if (!vehicle) return;
    
    // First check if deletion is allowed
    try {
      const eligibilityResponse = await vehicleApi.checkDeletionEligibility(id);
      const eligibility = eligibilityResponse.data.data;
      
      if (!eligibility.canDelete) {
        // Show detailed information about why deletion is not allowed
        let message = `\n❌ ${eligibility.message}\n\n`;
        
        if (eligibility.pendingBookings > 0) {
          message += `📋 Pending Booking Requests: ${eligibility.pendingBookings}\n`;
        }
        if (eligibility.confirmedBookings > 0) {
          message += `📅 Confirmed Bookings: ${eligibility.confirmedBookings}\n`;
        }
        if (eligibility.activeRentals > 0) {
          message += `🚗 Active Rentals: ${eligibility.activeRentals}\n`;
        }
        if (eligibility.completedBookings > 0) {
          message += `✅ Completed Bookings: ${eligibility.completedBookings}\n`;
        }
        if (eligibility.cancelledBookings > 0) {
          message += `❌ Cancelled Bookings: ${eligibility.cancelledBookings} (these don't block deletion)\n`;
        }
        
        message += `\n💡 To delete this vehicle, please:\n`;
        if (eligibility.pendingBookings > 0 || eligibility.confirmedBookings > 0 || eligibility.activeRentals > 0) {
          message += `- Cancel or wait for all bookings to complete\n`;
        }
        message += '- Or set vehicle status to MAINTENANCE to prevent new bookings';
        
        const userChoice = window.confirm(message);
        
        if (!userChoice) {
          return;
        }
        
        // User chose to force delete
        return handleForceDelete(id, vehicle, eligibility);
      }
    } catch (err) {
      console.error('Error checking deletion eligibility:', err);
      // Continue with normal deletion if check fails
    }
    
    // If we get here, deletion is allowed - confirm with user
    if (!window.confirm(`Are you sure you want to delete "${vehicle.name}"?\n\nThis action cannot be undone.`)) return;
    
    try {
      const response = await api.delete(`/vehicles/${id}`);
      if (response.data.success) {
        setVehicles(vehicles.filter(v => v.id !== id));
        alert('Vehicle deleted successfully!');
      } else {
        alert(response.data.message || 'Failed to delete vehicle');
      }
    } catch (err) {
      const errorMessage = err.response?.data?.message || err.response?.data?.error || 'Failed to delete vehicle';
      alert(errorMessage);
    }
  };

  // Handle force delete - cancels bookings and processes refunds
  const handleForceDelete = async (id, vehicle, eligibility) => {
    const confirmMessage = '⚠️ FORCE DELETE WARNING\n\n' +
      'You are about to permanently delete "' + vehicle.name + '".\n\n' +
      'This will:\n' +
      '• Cancel ' + (eligibility?.pendingBookings || 0) + ' pending booking(s)\n' +
      '• Cancel ' + (eligibility?.confirmedBookings || 0) + ' confirmed booking(s)\n' +
      '• Cancel ' + (eligibility?.activeRentals || 0) + ' active rental(s)\n' +
      '• Process FULL REFUNDS for all paid bookings\n' +
      '• Send notifications to affected customers\n\n' +
      'This action CANNOT be undone!\n\n' +
      'Type "DELETE" in the prompt below to confirm.';
    
    const userInput = window.prompt(confirmMessage);
    
    if (userInput !== 'DELETE') {
      alert('Force delete cancelled. Vehicle was not deleted.');
      return;
    }
    
    try {
      const response = await vehicleApi.forceDelete(id);
      if (response.data.success) {
        const result = response.data.data;
        setVehicles(vehicles.filter(v => v.id !== id));
        alert('✅ Vehicle deleted successfully!\n\n' +
          '📋 Bookings cancelled: ' + result.cancelledBookings + '\n' +
          '💰 Refunds processed: ' + result.refundedBookings + '\n\n' +
          'Affected customers have been notified.');
      } else {
        alert(response.data.message || 'Failed to force delete vehicle');
      }
    } catch (err) {
      const errorMessage = err.response?.data?.message || err.response?.data?.error || 'Failed to force delete vehicle';
      alert('Error: ' + errorMessage);
    }
  };

  // Quick status update function - uses dedicated endpoint
  const handleQuickStatusUpdate = async (vehicleId, newStatus) => {
    setUpdatingStatus(vehicleId);
    try {
      const response = await vehicleApi.updateStatus(vehicleId, newStatus);
      if (response.data.success) {
        setVehicles(vehicles.map(v => 
          v.id === vehicleId ? { ...v, status: newStatus } : v
        ));
      }
    } catch (err) {
      console.error('Status update error:', err);
      alert('Failed to update status: ' + (err.response?.data?.message || err.message));
    } finally {
      setUpdatingStatus(null);
    }
  };

  if (loading) {
    return <div className="text-center py-12">Loading vehicles...</div>;
  }

  return (
    <div className="max-w-7xl mx-auto px-4 py-12">
      <div className="flex justify-between items-center mb-8">
        <h1 className="text-4xl font-bold">Manage Vehicles</h1>
        <div className="flex gap-3">
          <button
            onClick={async () => {
              if (window.confirm('This will update all vehicle image URLs to use full URLs. Continue?')) {
                setMigrating(true);
                try {
                  const response = await imageApi.migrateImageUrls();
                  if (response.data.success) {
                    const { updatedCount, skippedCount } = response.data.data;
                    alert(`Migration complete! Updated ${updatedCount} vehicles, skipped ${skippedCount} vehicles.`);
                    fetchVehicles();
                  }
                } catch (error) {
                  alert('Migration failed: ' + (error.response?.data?.message || error.message));
                } finally {
                  setMigrating(false);
                }
              }
            }}
            disabled={migrating}
            className="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition disabled:opacity-50"
          >
            {migrating ? 'Migrating...' : '🔧 Fix Image URLs'}
          </button>
          <button
            onClick={() => setShowForm(!showForm)}
            className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition"
          >
            {showForm ? 'Cancel' : '+ Add Vehicle'}
          </button>
        </div>
      </div>

      {showForm && (
        <div className="card mb-8 bg-white rounded-xl shadow-lg p-6">
          <h2 className="text-2xl font-bold mb-6">Add New Vehicle</h2>
          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="grid grid-cols-2 md:grid-cols-3 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Vehicle Name *</label>
                <input
                  type="text"
                  name="name"
                  placeholder="Enter vehicle name"
                  value={formData.name}
                  onChange={handleChange}
                  required
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Model *</label>
                <input
                  type="text"
                  name="model"
                  placeholder="e.g., 2023"
                  value={formData.model}
                  onChange={handleChange}
                  required
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Registration Number *</label>
                <input
                  type="text"
                  name="registrationNumber"
                  placeholder="e.g., ABC-1234"
                  value={formData.registrationNumber}
                  onChange={handleChange}
                  required
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Daily Rate (₹) *</label>
                <input
                  type="number"
                  name="dailyRate"
                  placeholder="Enter daily rate"
                  value={formData.dailyRate}
                  onChange={handleChange}
                  required
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Vehicle Type</label>
                <select
                  name="vehicleType"
                  value={formData.vehicleType}
                  onChange={handleChange}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  <option value="Sedan">Sedan</option>
                  <option value="SUV">SUV</option>
                  <option value="Hatchback">Hatchback</option>
                  <option value="Truck">Truck</option>
                  <option value="Van">Van</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Transmission</label>
                <select
                  name="transmission"
                  value={formData.transmission}
                  onChange={handleChange}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  <option value="Automatic">Automatic</option>
                  <option value="Manual">Manual</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Seating Capacity</label>
                <input
                  type="number"
                  name="capacity"
                  placeholder="e.g., 5"
                  value={formData.capacity}
                  onChange={handleChange}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Mileage (km/l)</label>
                <input
                  type="number"
                  name="mileage"
                  placeholder="e.g., 20"
                  value={formData.mileage}
                  onChange={handleChange}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>
            </div>

            {/* Image Upload Section */}
            <div className="border-2 border-dashed border-gray-300 rounded-lg p-4">
              <div className="flex flex-col items-center">
                <input
                  type="file"
                  ref={fileInputRef}
                  accept="image/*"
                  onChange={(e) => handleImageUpload(e, false)}
                  className="hidden"
                />
                
                {formData.imageUrl ? (
                  <div className="relative">
                    <img 
                      src={formData.imageUrl} 
                      alt="Vehicle preview" 
                      className="w-48 h-32 object-cover rounded-lg"
                    />
                    <button
                      type="button"
                      onClick={() => setFormData(prev => ({ ...prev, imageUrl: '' }))}
                      className="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 w-6 h-6 flex items-center justify-center"
                    >
                      ×
                    </button>
                  </div>
                ) : (
                  <div className="text-center">
                    {uploading ? (
                      <div className="w-full max-w-xs bg-gray-200 rounded-full h-4 mb-2">
                        <div 
                          className="bg-blue-600 h-4 rounded-full transition-all"
                          style={{ width: `${uploadProgress}%` }}
                        />
                        <p className="text-sm text-gray-600 mt-1">Uploading... {uploadProgress}%</p>
                      </div>
                    ) : (
                      <>
                        <div className="text-4xl text-gray-400 mb-2">📁</div>
                        <p className="text-gray-500 mb-2">Click to upload vehicle image</p>
                        <button
                          type="button"
                          onClick={() => triggerFileInput(false)}
                          className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition"
                        >
                          Choose Image
                        </button>
                        <p className="text-xs text-gray-400 mt-2">Max 5MB (JPG, PNG, GIF)</p>
                      </>
                    )}
                  </div>
                )}
              </div>
            </div>

            <button type="submit" className="w-full px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition font-medium">
              Add Vehicle
            </button>
          </form>
        </div>
      )}

      {/* Edit Modal */}
      {editingVehicle && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-xl shadow-2xl p-6 w-full max-w-2xl mx-4 max-h-[90vh] overflow-y-auto">
            <h2 className="text-2xl font-bold mb-4">Edit Vehicle</h2>
            <p className="text-gray-600 mb-4">{editingVehicle.name} - {editingVehicle.model}</p>
            <form onSubmit={handleUpdate} className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Vehicle Name *</label>
                  <input
                    type="text"
                    name="name"
                    value={editFormData.name}
                    onChange={handleEditChange}
                    required
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Model *</label>
                  <input
                    type="text"
                    name="model"
                    value={editFormData.model}
                    onChange={handleEditChange}
                    required
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Registration Number *</label>
                  <input
                    type="text"
                    name="registrationNumber"
                    value={editFormData.registrationNumber}
                    onChange={handleEditChange}
                    required
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Daily Rate (₹) *</label>
                  <input
                    type="number"
                    name="dailyRate"
                    value={editFormData.dailyRate}
                    onChange={handleEditChange}
                    required
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Vehicle Type</label>
                  <select
                    name="vehicleType"
                    value={editFormData.vehicleType}
                    onChange={handleEditChange}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="Sedan">Sedan</option>
                    <option value="SUV">SUV</option>
                    <option value="Hatchback">Hatchback</option>
                    <option value="Truck">Truck</option>
                    <option value="Van">Van</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Fuel Type</label>
                  <select
                    name="fuelType"
                    value={editFormData.fuelType}
                    onChange={handleEditChange}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="Petrol">Petrol</option>
                    <option value="Diesel">Diesel</option>
                    <option value="Electric">Electric</option>
                    <option value="Hybrid">Hybrid</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Transmission</label>
                  <select
                    name="transmission"
                    value={editFormData.transmission}
                    onChange={handleEditChange}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="Automatic">Automatic</option>
                    <option value="Manual">Manual</option>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Seating Capacity</label>
                  <input
                    type="number"
                    name="capacity"
                    value={editFormData.capacity}
                    onChange={handleEditChange}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Mileage (km/l)</label>
                  <input
                    type="number"
                    name="mileage"
                    value={editFormData.mileage}
                    onChange={handleEditChange}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Status</label>
                  <select
                    name="status"
                    value={editFormData.status}
                    onChange={handleEditChange}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  >
                    <option value="AVAILABLE">Available</option>
                    <option value="MAINTENANCE">Maintenance</option>
                    <option value="RENTED">Rented</option>
                  </select>
                </div>
              </div>
              
              {/* Image Upload in Edit Mode */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Vehicle Image</label>
                <div className="border-2 border-dashed border-gray-300 rounded-lg p-3">
                  <input
                    type="file"
                    ref={editFileInputRef}
                    accept="image/*"
                    onChange={(e) => handleImageUpload(e, true)}
                    className="hidden"
                  />
                  
                  {editFormData.imageUrl ? (
                    <div className="relative">
                      <img 
                        src={editFormData.imageUrl} 
                        alt="Vehicle preview" 
                        className="w-full h-40 object-cover rounded-lg"
                      />
                      <button
                        type="button"
                        onClick={() => setEditFormData(prev => ({ ...prev, imageUrl: '' }))}
                        className="absolute -top-2 -right-2 bg-red-500 text-white rounded-full p-1 w-6 h-6 flex items-center justify-center"
                      >
                        ×
                      </button>
                    </div>
                  ) : (
                    <div className="text-center py-4">
                      {uploading ? (
                        <div className="w-full bg-gray-200 rounded-full h-4">
                          <div 
                            className="bg-blue-600 h-4 rounded-full transition-all"
                            style={{ width: `${uploadProgress}%` }}
                          />
                          <p className="text-sm text-gray-600 mt-1">Uploading... {uploadProgress}%</p>
                        </div>
                      ) : (
                        <>
                          <div className="text-3xl text-gray-400 mb-2">📷</div>
                          <button
                            type="button"
                            onClick={() => triggerFileInput(true)}
                            className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition text-sm"
                          >
                            Upload New Image
                          </button>
                        </>
                      )}
                    </div>
                  )}
                </div>
              </div>
              
              <div className="flex gap-3">
                <button
                  type="submit"
                  className="flex-1 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition font-medium"
                >
                  Update
                </button>
                <button
                  type="button"
                  onClick={() => setEditingVehicle(null)}
                  className="flex-1 px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition font-medium"
                >
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <div className="overflow-x-auto">
        <table className="w-full bg-white rounded-xl shadow-lg overflow-hidden">
          <thead>
            <tr className="bg-gray-100 border-b">
              <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">Image</th>
              <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">Name</th>
              <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">Model</th>
              <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">Type</th>
              <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">Daily Rate</th>
              <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">Status</th>
              <th className="px-4 py-3 text-left text-sm font-semibold text-gray-700">Actions</th>
            </tr>
          </thead>
          <tbody>
            {vehicles.map(vehicle => (
              <tr key={vehicle.id} className="border-b hover:bg-gray-50">
                <td className="px-4 py-3">
                  {vehicle.imageUrl ? (
                    <img 
                      src={vehicle.imageUrl} 
                      alt={vehicle.name}
                      className="w-16 h-12 object-cover rounded-lg"
                      onError={(e) => {
                        e.target.style.display = 'none';
                        e.target.nextSibling.style.display = 'block';
                      }}
                    />
                  ) : null}
                  <div className={`w-16 h-12 bg-gray-200 rounded-lg flex items-center justify-center text-2xl ${
                    vehicle.imageUrl ? 'hidden' : 'block'
                  }`}>
                    {vehicle.vehicleType === 'Sedan' ? '🚗' : 
                     vehicle.vehicleType === 'SUV' ? '🚙' : 
                     vehicle.vehicleType === 'Hatchback' ? '🚐' : '🚗'}
                  </div>
                </td>
                <td className="px-4 py-3 font-medium">{vehicle.name}</td>
                <td className="px-4 py-3 text-gray-600">{vehicle.model}</td>
                <td className="px-4 py-3 text-gray-600">{vehicle.vehicleType}</td>
                <td className="px-4 py-3 font-semibold text-green-600">₹{vehicle.dailyRate}</td>
                <td className="px-4 py-3">
                  {updatingStatus === vehicle.id ? (
                    <span className="text-gray-500 text-sm">Updating...</span>
                  ) : (
                    <div className="relative">
                      <select
                        value={vehicle.status}
                        onChange={(e) => handleQuickStatusUpdate(vehicle.id, e.target.value)}
                        className={`appearance-none px-3 py-1.5 pr-8 rounded-lg text-white text-xs font-semibold cursor-pointer transition-all hover:opacity-90 focus:outline-none focus:ring-2 focus:ring-offset-1 ${
                          vehicle.status === 'AVAILABLE' ? 'bg-green-600 focus:ring-green-400' : 
                          vehicle.status === 'MAINTENANCE' ? 'bg-yellow-600 focus:ring-yellow-400' : 'bg-red-600 focus:ring-red-400'
                        }`}
                      >
                        <option value="AVAILABLE">✓ Available</option>
                        <option value="MAINTENANCE">🔧 Maintenance</option>
                        <option value="RENTED">🚗 Rented</option>
                      </select>
                      <div className="absolute right-2 top-1/2 transform -translate-y-1/2 pointer-events-none">
                        <svg className="w-3 h-3 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M19 9l-7 7-7-7" />
                        </svg>
                      </div>
                    </div>
                  )}
                </td>
                <td className="px-4 py-3">
                  <div className="flex gap-2">
                    <button
                      onClick={() => handleEdit(vehicle)}
                      className="text-blue-600 hover:text-blue-800 font-medium text-sm px-2 py-1 bg-blue-50 rounded hover:bg-blue-100 transition"
                    >
                      Edit
                    </button>
                    <button
                      onClick={() => handleDelete(vehicle.id)}
                      className="text-red-600 hover:text-red-800 font-medium text-sm px-2 py-1 bg-red-50 rounded hover:bg-red-100 transition"
                    >
                      Delete
                    </button>
                  </div>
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
