INSERT INTO roles (id, name, description) VALUES
  (1, 'ADMIN',    'Administrador de la plazoleta'),
  (2, 'OWNER',    'Propietario de restaurante'),
  (3, 'EMPLOYEE', 'Empleado de restaurante'),
  (4, 'CUSTOMER', 'Cliente de la plazoleta')
ON CONFLICT (id) DO NOTHING;