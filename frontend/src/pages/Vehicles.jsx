import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import toast from 'react-hot-toast';
import { vehicleAPI, customerAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { hasPermission, PERMISSIONS } from '../utils/permissions';
import Layout from '../components/Layout';
import LoadingSpinner from '../components/LoadingSpinner';
import Modal from '../components/Modal';
import { Plus, Search, Edit, Trash2 } from 'lucide-react';
import '../styles/Page.css';

function Vehicles() {
  const { user } = useAuth();
  const [showForm, setShowForm] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [editingVehicle, setEditingVehicle] = useState(null);
  const [formData, setFormData] = useState({
    customerId: '',
    make: '',
    model: '',
    year: new Date().getFullYear(),
    vin: '',
    licensePlate: '',
    color: '',
    mileage: 0
  });

  const queryClient = useQueryClient();

  // Check permissions
  const canCreate = hasPermission(user?.role, PERMISSIONS.VEHICLE_CREATE);
  const canEdit = hasPermission(user?.role, PERMISSIONS.VEHICLE_EDIT);
  const canDelete = hasPermission(user?.role, PERMISSIONS.VEHICLE_DELETE);

  const { data: vehicles, isLoading } = useQuery({
    queryKey: ['vehicles'],
    queryFn: async () => {
      const response = await vehicleAPI.getAll();
      return response.data;
    },
  });

  const { data: customers } = useQuery({
    queryKey: ['customers'],
    queryFn: async () => {
      const response = await customerAPI.getAll();
      return response.data;
    },
  });

  const createMutation = useMutation({
    mutationFn: vehicleAPI.create,
    onSuccess: () => {
      queryClient.invalidateQueries(['vehicles']);
      toast.success('Vehicle created successfully!');
      resetForm();
    },
    onError: (error) => {
      toast.error(error.response?.data?.message || 'Failed to create vehicle');
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }) => vehicleAPI.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries(['vehicles']);
      toast.success('Vehicle updated successfully!');
      resetForm();
    },
    onError: (error) => {
      toast.error(error.response?.data?.message || 'Failed to update vehicle');
    },
  });

  const deleteMutation = useMutation({
    mutationFn: vehicleAPI.delete,
    onSuccess: () => {
      queryClient.invalidateQueries(['vehicles']);
      toast.success('Vehicle deleted successfully!');
    },
    onError: (error) => {
      toast.error(error.response?.data?.message || 'Failed to delete vehicle');
    },
  });

  const handleSubmit = (e) => {
    e.preventDefault();
    if (editingVehicle) {
      updateMutation.mutate({ id: editingVehicle.id, data: formData });
    } else {
      createMutation.mutate(formData);
    }
  };

  const handleEdit = (vehicle) => {
    setEditingVehicle(vehicle);
    setFormData({
      customerId: vehicle.customerId,
      make: vehicle.make,
      model: vehicle.model,
      year: vehicle.year,
      vin: vehicle.vin,
      licensePlate: vehicle.licensePlate,
      color: vehicle.color || '',
      mileage: vehicle.mileage || 0
    });
    setShowForm(true);
  };

  const handleDelete = (id) => {
    if (window.confirm('Are you sure you want to delete this vehicle?')) {
      deleteMutation.mutate(id);
    }
  };

  const resetForm = () => {
    setFormData({
      customerId: '',
      make: '',
      model: '',
      year: new Date().getFullYear(),
      vin: '',
      licensePlate: '',
      color: '',
      mileage: 0
    });
    setEditingVehicle(null);
    setShowForm(false);
  };

  const getCustomerName = (customerId) => {
    const customer = customers?.find(c => c.id === customerId);
    return customer ? `${customer.firstName} ${customer.lastName}` : 'Unknown';
  };

  const filteredVehicles = vehicles?.filter(vehicle =>
    `${vehicle.make} ${vehicle.model} ${vehicle.licensePlate} ${getCustomerName(vehicle.customerId)}`
      .toLowerCase()
      .includes(searchQuery.toLowerCase())
  ) || [];

  return (
    <Layout>
      <div className="page-container">
        <div className="page-header">
          <h1>Vehicles</h1>
          {canCreate && (
            <button onClick={() => setShowForm(!showForm)} className="btn-primary">
              <Plus size={20} />
              Add Vehicle
            </button>
          )}
        </div>

        <div className="search-bar">
          <Search size={20} />
          <input
            type="text"
            placeholder="Search vehicles..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
        </div>

        <Modal
          isOpen={showForm}
          onClose={resetForm}
          title={editingVehicle ? 'Edit Vehicle' : 'New Vehicle'}
        >
          <form onSubmit={handleSubmit}>
            <select
              value={formData.customerId}
              onChange={(e) => setFormData({...formData, customerId: e.target.value})}
              required
            >
              <option value="">Select Customer</option>
              {customers?.map(customer => (
                <option key={customer.id} value={customer.id}>
                  {customer.firstName} {customer.lastName}
                </option>
              ))}
            </select>
            <div className="form-row">
              <input
                type="text"
                placeholder="Make"
                value={formData.make}
                onChange={(e) => setFormData({...formData, make: e.target.value})}
                required
              />
              <input
                type="text"
                placeholder="Model"
                value={formData.model}
                onChange={(e) => setFormData({...formData, model: e.target.value})}
                required
              />
            </div>
            <div className="form-row">
              <input
                type="number"
                placeholder="Year"
                value={formData.year}
                onChange={(e) => setFormData({...formData, year: parseInt(e.target.value)})}
                required
              />
              <input
                type="text"
                placeholder="Color"
                value={formData.color}
                onChange={(e) => setFormData({...formData, color: e.target.value})}
              />
            </div>
            <input
              type="text"
              placeholder="VIN"
              value={formData.vin}
              onChange={(e) => setFormData({...formData, vin: e.target.value})}
              required
            />
            <input
              type="text"
              placeholder="License Plate"
              value={formData.licensePlate}
              onChange={(e) => setFormData({...formData, licensePlate: e.target.value})}
              required
            />
            <input
              type="number"
              placeholder="Mileage"
              value={formData.mileage}
              onChange={(e) => setFormData({...formData, mileage: parseInt(e.target.value)})}
            />
            <div className="form-actions">
              <button type="submit" className="btn-primary">
                {editingVehicle ? 'Update' : 'Create'}
              </button>
              <button type="button" onClick={resetForm} className="btn-secondary">
                Cancel
              </button>
            </div>
          </form>
        </Modal>

        {isLoading ? (
          <LoadingSpinner fullScreen={false} size="large" />
        ) : (
          <div className="data-table">
            <table>
              <thead>
                <tr>
                  <th>Customer</th>
                  <th>Vehicle</th>
                  <th>Year</th>
                  <th>VIN</th>
                  <th>License Plate</th>
                  <th>Mileage</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredVehicles.map((vehicle) => (
                  <tr key={vehicle.id}>
                    <td>{getCustomerName(vehicle.customerId)}</td>
                    <td>{vehicle.make} {vehicle.model}</td>
                    <td>{vehicle.year}</td>
                    <td>{vehicle.vin}</td>
                    <td>{vehicle.licensePlate}</td>
                    <td>{vehicle.mileage || 'N/A'}</td>
                    <td className="actions">
                      {canEdit && (
                        <button onClick={() => handleEdit(vehicle)} className="btn-icon">
                          <Edit size={18} />
                        </button>
                      )}
                      {canDelete && (
                        <button onClick={() => handleDelete(vehicle.id)} className="btn-icon danger">
                          <Trash2 size={18} />
                        </button>
                      )}
                      {!canEdit && !canDelete && <span>-</span>}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            {filteredVehicles.length === 0 && (
              <p className="no-data">No vehicles found.</p>
            )}
          </div>
        )}
      </div>
    </Layout>
  );
}

export default Vehicles;
