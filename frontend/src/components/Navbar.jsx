import { useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const nav = useNavigate();

  return (
    <header className="nav">
      <strong>🎓 Sistema de Matrículas PUC</strong>
      <span className="nav-user">{user.nome} · {user.perfil}</span>
      <button className="btn-sec" onClick={() => { logout(); nav('/login'); }}>Sair</button>
    </header>
  );
}