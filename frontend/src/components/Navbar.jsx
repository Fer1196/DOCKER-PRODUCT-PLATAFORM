import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-brand">
        <Link to="/">🛍️ Plataforma</Link>
      </div>
      <div className="navbar-links">
        <Link to="/products">Productos</Link>
        {isAuthenticated && <Link to="/orders">Mis Pedidos</Link>}
      </div>
      <div className="navbar-auth">
        {isAuthenticated ? (
          <>
            <span className="user-info">Hola, {user.name} ({user.role})</span>
            <button onClick={handleLogout} className="btn-logout">Cerrar Sesión</button>
          </>
        ) : (
          <>
            <Link to="/login" className="btn-link">Iniciar Sesión</Link>
            <Link to="/register" className="btn-primary">Registrarse</Link>
          </>
        )}
      </div>
    </nav>
  );
}
