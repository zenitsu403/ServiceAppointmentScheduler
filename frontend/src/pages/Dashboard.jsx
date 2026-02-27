import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { appointmentAPI, customerAPI, vehicleAPI } from '../services/api';
import Layout from '../components/Layout';
import { Calendar, Users, Car } from 'lucide-react';
import '../styles/Dashboard.css';

function Dashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();

  // Fetch dashboard data
  const { data: appointments } = useQuery({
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

  const stats = [
    {
      title: 'Total Appointments',
      value: appointments?.length || 0,
      icon: Calendar,
      color: '#3b82f6',
      link: '/appointments'
    },
    {
      title: 'Total Customers',
      value: customers?.length || 0,
      icon: Users,
      color: '#10b981',
      link: '/customers'
    },
    {
      title: 'Total Vehicles',
      value: vehicles?.length || 0,
      icon: Car,
      color: '#f59e0b',
      link: '/vehicles'
    },
  ];

  const todayAppointments = appointments?.filter(apt => {
    const today = new Date().toISOString().split('T')[0];
    return apt.appointmentDate === today;
  }) || [];

  return (
    <Layout>
      <div className="dashboard">
        <div className="dashboard-header">
          <h1>Welcome back, {user?.firstName}!</h1>
          <p>Here's what's happening with your service center today.</p>
        </div>

        <div className="stats-grid">
          {stats.map((stat, index) => {
            const Icon = stat.icon;
            return (
              <div 
                key={index} 
                className="stat-card"
                onClick={() => navigate(stat.link)}
                style={{ borderLeftColor: stat.color }}
              >
                <div className="stat-icon" style={{ backgroundColor: `${stat.color}20` }}>
                  <Icon size={24} color={stat.color} />
                </div>
                <div className="stat-content">
                  <h3>{stat.title}</h3>
                  <p className="stat-value">{stat.value}</p>
                </div>
              </div>
            );
          })}
        </div>

        <div className="dashboard-section">
          <h2>Today's Appointments ({todayAppointments.length})</h2>
          {todayAppointments.length > 0 ? (
            <div className="appointments-list">
              {todayAppointments.map((apt) => (
                <div key={apt.id} className="appointment-item">
                  <div className="appointment-time">{apt.appointmentTime}</div>
                  <div className="appointment-details">
                    <p className="appointment-service">{apt.serviceType}</p>
                    <p className="appointment-status">{apt.status}</p>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <p className="no-data">No appointments scheduled for today.</p>
          )}
        </div>

        <div className="quick-actions">
          <h2>Quick Actions</h2>
          <div className="action-buttons">
            <button onClick={() => navigate('/appointments')} className="btn-action">
              Schedule Appointment
            </button>
            <button onClick={() => navigate('/customers')} className="btn-action">
              Add Customer
            </button>
            <button onClick={() => navigate('/vehicles')} className="btn-action">
              Add Vehicle
            </button>
          </div>
        </div>
      </div>
    </Layout>
  );
}

export default Dashboard;

