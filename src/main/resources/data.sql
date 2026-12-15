INSERT INTO roles (id, name, description) VALUES
  (1, 'ADMIN',    'Administrador de la plazoleta'),
  (2, 'OWNER',    'Propietario de restaurante'),
  (3, 'EMPLOYEE', 'Empleado de restaurante'),
  (4, 'CUSTOMER', 'Cliente de la plazoleta')
ON CONFLICT (id) DO NOTHING;

-- Administrador inicial (solo desarrollo). Clave: Admin123*
INSERT INTO users (first_name, last_name, document_number, phone, birth_date, email, password, role_id) VALUES
  ('Admin', 'Plazoleta', '1000000000', '+573000000000', '1990-01-01', 'admin@plazoleta.com',
   '$2a$10$ncZ3VgHGv3y6570uNphRju.Taq6YUgL92ptjeWCndB0rXL2mRuqwu', 1)
ON CONFLICT DO NOTHING;