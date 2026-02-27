import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import toast from 'react-hot-toast';
import { appointmentAPI, customerAPI, vehicleAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { hasPermission, PERMISSIONS } from '../utils/permissions';
import Layout from '../components/Layout';
import LoadingSpinner from '../components/LoadingSpinner';
import Modal from '../components/Modal';
import { Plus, Calendar as CalendarIcon } from 'lucide-react';
import '../styles/Page.css';

function Appointments() {
  const { user } = useAuth();
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    customerId: '',
    vehicleId: '',
    serviceType: '',
    appointmentDate: '',
    appointmentTime: '',
    description: '',
    estimatedDuration: 60,
    estimatedCost: 0
  });

  const queryClient = useQueryClient();

  // Check permissions
  const canCreate = hasPermission(user?.role, PERMISSIONS.APPOINTMENT_CREATE);
  const canEditStatus = hasPermission(user?.role, PERMISSIONS.APPOINTMENT_EDIT_STATUS);
  const canDelete = hasPermission(user?.role, PERMISSIONS.APPOINTMENT_DELETE);

  const { data: appointments, isLoading } = useQuery({
    queryKey: ['appointments'],
    queryFn: async () => {
      const response = await appointmentAPI.getAll();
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

  const { data: vehicles } = useQuery({
    queryKey: ['vehicles'],
    queryFn: async () => {
      const response = await vehicleAPI.getAll();
      return response.data;
    },
  });

  const createMutation = useMutation({
    mutationFn: appointmentAPI.create,
    onSuccess: () => {
      queryClient.invalidateQueries(['appointments']);
      toast.success('Appointment created successfully!');
      resetForm();
    },
    onError: (error) => {
      toast.error(error.response?.data?.message || 'Failed to create appointment');
    },
  });

  const updateStatusMutation = useMutation({
    mutationFn: ({ id, status }) => appointmentAPI.updateStatus(id, status),
    onSuccess: () => {
      queryClient.invalidateQueries(['appointments']);
      toast.success('Appointment status updated successfully!');
    },
    onError: (error) => {
      toast.error(error.response?.data?.message || 'Failed to update appointment status');
    },
  });

  const handleSubmit = (e) => {
    e.preventDefault();
    createMutation.mutate(formData);
  };

  const handleStatusChange = (id, newStatus, currentStatus) => {
    // Prevent reversing completed or cancelled appointments
    if ((currentStatus === 'COMPLETED' || currentStatus === 'CANCELLED') &&
        newStatus !== currentStatus) {
      const action = currentStatus === 'COMPLETED' ? 'completed' : 'cancelled';
      if (!window.confirm(`This appointment is already ${action}. Are you sure you want to change it to ${newStatus}?`)) {
        return;
      }
    }
    updateStatusMutation.mutate({ id, status: newStatus });
  };

  const resetForm = () => {
    setFormData({
      customerId: '',
      vehicleId: '',
      serviceType: '',
      appointmentDate: '',
      appointmentTime: '',
      description: '',
      estimatedDuration: 60,
      estimatedCost: 0
    });
    setShowForm(false);
  };

  const getCustomerName = (customerId) => {
    const customer = customers?.find(c => c.id === customerId);
    return customer ? `${customer.firstName} ${customer.lastName}` : 'Unknown';
  };

  const getVehicleInfo = (vehicleId) => {
    const vehicle = vehicles?.find(v => v.id === vehicleId);
    return vehicle ? `${vehicle.make} ${vehicle.model} (${vehicle.licensePlate})` : 'Unknown';
  };

  const customerVehicles = vehicles?.filter(v => v.customerId === formData.customerId) || [];

  const statusColors = {
    SCHEDULED: '#3b82f6',
    CONFIRMED: '#10b981',
    IN_PROGRESS: '#f59e0b',
    COMPLETED: '#6b7280',
    CANCELLED: '#ef4444',
    NO_SHOW: '#9ca3af'
  };

  return (
    <Layout>
      <div className="page-container">
        <div className="page-header">
          <h1>Appointments</h1>
          {canCreate && (
            <button onClick={() => setShowForm(!showForm)} className="btn-primary">
              <Plus size={20} />
              Schedule Appointment
            </button>
          )}
        </div>

        <Modal
          isOpen={showForm}
          onClose={resetForm}
          title="New Appointment"
        >
          <form onSubmit={handleSubmit}>
            <select
              value={formData.customerId}
              onChange={(e) => setFormData({...formData, customerId: e.target.value, vehicleId: ''})}
              required
            >
              <option value="">Select Customer</option>
              {customers?.map(customer => (
                <option key={customer.id} value={customer.id}>
                  {customer.firstName} {customer.lastName}
                </option>
              ))}
            </select>

            <select
              value={formData.vehicleId}
              onChange={(e) => setFormData({...formData, vehicleId: e.target.value})}
              required
              disabled={!formData.customerId}
            >
              <option value="">Select Vehicle</option>
              {customerVehicles.map(vehicle => (
                <option key={vehicle.id} value={vehicle.id}>
                  {vehicle.make} {vehicle.model} ({vehicle.licensePlate})
                </option>
              ))}
            </select>

            <input
              type="text"
              placeholder="Service Type (e.g., Oil Change, Brake Service)"
              value={formData.serviceType}
              onChange={(e) => setFormData({...formData, serviceType: e.target.value})}
              required
            />

            <div className="form-row">
              <input
                type="date"
                value={formData.appointmentDate}
                onChange={(e) => setFormData({...formData, appointmentDate: e.target.value})}
                required
              />
              <input
                type="time"
                value={formData.appointmentTime}
                onChange={(e) => setFormData({...formData, appointmentTime: e.target.value})}
                required
              />
            </div>

            <textarea
              placeholder="Description"
              value={formData.description}
              onChange={(e) => setFormData({...formData, description: e.target.value})}
              rows="3"
            />

            <div className="form-row">
              <input
                type="number"
                placeholder="Estimated Duration (minutes)"
                value={formData.estimatedDuration}
                onChange={(e) => setFormData({...formData, estimatedDuration: parseInt(e.target.value)})}
              />
              <input
                type="number"
                placeholder="Estimated Cost ($)"
                value={formData.estimatedCost}
                onChange={(e) => setFormData({...formData, estimatedCost: parseFloat(e.target.value)})}
                step="0.01"
              />
            </div>

            <div className="form-actions">
              <button type="submit" className="btn-primary">Create Appointment</button>
              <button type="button" onClick={resetForm} className="btn-secondary">Cancel</button>
            </div>
          </form>
        </Modal>

        {isLoading ? (
          <LoadingSpinner fullScreen={false} size="large" />
        ) : (
          <div className="appointments-grid">
            {appointments?.map((appointment) => (
              <div key={appointment.id} className="appointment-card">
                <div className="appointment-header">
                  <CalendarIcon size={20} />
                  <span className="appointment-date">
                    {appointment.appointmentDate} at {appointment.appointmentTime}
                  </span>
                </div>
                <h3>{appointment.serviceType}</h3>
                <p><strong>Customer:</strong> {getCustomerName(appointment.customerId)}</p>
                <p><strong>Vehicle:</strong> {getVehicleInfo(appointment.vehicleId)}</p>
                {appointment.description && <p><strong>Notes:</strong> {appointment.description}</p>}
                <div className="appointment-footer">
                  {canEditStatus ? (
                    <select
                      value={appointment.status}
                      onChange={(e) => handleStatusChange(appointment.id, e.target.value, appointment.status)}
                      style={{ borderColor: statusColors[appointment.status] }}
                      className="status-select"
                    >
                      <option value="SCHEDULED">Scheduled</option>
                      <option value="CONFIRMED">Confirmed</option>
                      <option value="IN_PROGRESS">In Progress</option>
                      <option value="COMPLETED">Completed</option>
                      <option value="CANCELLED">Cancelled</option>
                      <option value="NO_SHOW">No Show</option>
                    </select>
                  ) : (
                    <span style={{
                      color: statusColors[appointment.status],
                      fontWeight: 600,
                      fontSize: '14px'
                    }}>
                      {appointment.status.replace('_', ' ')}
                    </span>
                  )}
                  {appointment.estimatedCost > 0 && (
                    <span className="cost">${appointment.estimatedCost.toFixed(2)}</span>
                  )}
                </div>
              </div>
            ))}
            {appointments?.length === 0 && (
              <p className="no-data">No appointments scheduled.</p>
            )}
          </div>
        )}
      </div>
    </Layout>
  );
}

export default Appointments;
