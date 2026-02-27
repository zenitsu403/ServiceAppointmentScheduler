/**
 * Role-Based Access Control (RBAC) Utilities
 * 
 * Role Hierarchy:
 * - ADMIN: Full access to everything
 * - MANAGER: Read all, manage appointments
 * - SERVICE_ADVISOR: Manage customers, vehicles, appointments
 * - TECHNICIAN: View appointments, update appointment status only
 */

// Role definitions
export const ROLES = {
  ADMIN: 'ADMIN',
  MANAGER: 'MANAGER',
  SERVICE_ADVISOR: 'SERVICE_ADVISOR',
  TECHNICIAN: 'TECHNICIAN'
};

// Permission definitions
export const PERMISSIONS = {
  // Customer permissions
  CUSTOMER_VIEW: 'customer:view',
  CUSTOMER_CREATE: 'customer:create',
  CUSTOMER_EDIT: 'customer:edit',
  CUSTOMER_DELETE: 'customer:delete',
  
  // Vehicle permissions
  VEHICLE_VIEW: 'vehicle:view',
  VEHICLE_CREATE: 'vehicle:create',
  VEHICLE_EDIT: 'vehicle:edit',
  VEHICLE_DELETE: 'vehicle:delete',
  
  // Appointment permissions
  APPOINTMENT_VIEW: 'appointment:view',
  APPOINTMENT_CREATE: 'appointment:create',
  APPOINTMENT_EDIT_STATUS: 'appointment:edit_status',
  APPOINTMENT_DELETE: 'appointment:delete',
};

// Role-to-permissions mapping
const rolePermissions = {
  [ROLES.ADMIN]: [
    // Admin has all permissions
    PERMISSIONS.CUSTOMER_VIEW,
    PERMISSIONS.CUSTOMER_CREATE,
    PERMISSIONS.CUSTOMER_EDIT,
    PERMISSIONS.CUSTOMER_DELETE,
    PERMISSIONS.VEHICLE_VIEW,
    PERMISSIONS.VEHICLE_CREATE,
    PERMISSIONS.VEHICLE_EDIT,
    PERMISSIONS.VEHICLE_DELETE,
    PERMISSIONS.APPOINTMENT_VIEW,
    PERMISSIONS.APPOINTMENT_CREATE,
    PERMISSIONS.APPOINTMENT_EDIT_STATUS,
    PERMISSIONS.APPOINTMENT_DELETE,
  ],
  
  [ROLES.MANAGER]: [
    // Manager can view all, manage appointments
    PERMISSIONS.CUSTOMER_VIEW,
    PERMISSIONS.VEHICLE_VIEW,
    PERMISSIONS.APPOINTMENT_VIEW,
    PERMISSIONS.APPOINTMENT_EDIT_STATUS,
  ],
  
  [ROLES.SERVICE_ADVISOR]: [
    // Service Advisor can manage customers, vehicles, and appointments
    PERMISSIONS.CUSTOMER_VIEW,
    PERMISSIONS.CUSTOMER_CREATE,
    PERMISSIONS.CUSTOMER_EDIT,
    PERMISSIONS.VEHICLE_VIEW,
    PERMISSIONS.VEHICLE_CREATE,
    PERMISSIONS.VEHICLE_EDIT,
    PERMISSIONS.APPOINTMENT_VIEW,
    PERMISSIONS.APPOINTMENT_CREATE,
    PERMISSIONS.APPOINTMENT_EDIT_STATUS,
  ],
  
  [ROLES.TECHNICIAN]: [
    // Technician can only view appointments and update status
    PERMISSIONS.APPOINTMENT_VIEW,
    PERMISSIONS.APPOINTMENT_EDIT_STATUS,
  ],
};

/**
 * Check if a user has a specific permission
 * @param {string} userRole - The user's role
 * @param {string} permission - The permission to check
 * @returns {boolean} - True if user has permission
 */
export const hasPermission = (userRole, permission) => {
  if (!userRole) return false;
  const permissions = rolePermissions[userRole] || [];
  return permissions.includes(permission);
};

/**
 * Check if a user has any of the specified permissions
 * @param {string} userRole - The user's role
 * @param {string[]} permissions - Array of permissions to check
 * @returns {boolean} - True if user has at least one permission
 */
export const hasAnyPermission = (userRole, permissions) => {
  return permissions.some(permission => hasPermission(userRole, permission));
};

/**
 * Check if a user has all of the specified permissions
 * @param {string} userRole - The user's role
 * @param {string[]} permissions - Array of permissions to check
 * @returns {boolean} - True if user has all permissions
 */
export const hasAllPermissions = (userRole, permissions) => {
  return permissions.every(permission => hasPermission(userRole, permission));
};

/**
 * Get all permissions for a role
 * @param {string} userRole - The user's role
 * @returns {string[]} - Array of permissions
 */
export const getRolePermissions = (userRole) => {
  return rolePermissions[userRole] || [];
};

/**
 * Check if user can access a specific page
 * @param {string} userRole - The user's role
 * @param {string} page - The page name (customers, vehicles, appointments)
 * @returns {boolean} - True if user can access the page
 */
export const canAccessPage = (userRole, page) => {
  switch (page) {
    case 'customers':
      return hasPermission(userRole, PERMISSIONS.CUSTOMER_VIEW);
    case 'vehicles':
      return hasPermission(userRole, PERMISSIONS.VEHICLE_VIEW);
    case 'appointments':
      return hasPermission(userRole, PERMISSIONS.APPOINTMENT_VIEW);
    case 'dashboard':
      return true; // All authenticated users can access dashboard
    default:
      return false;
  }
};

