import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './AuthContext';
import Navbar from './components/Navbar';
import Login from './pages/Login';
import Aluno from './pages/Aluno';
import Professor from './pages/Professor';
import Secretaria from './pages/Secretaria';

function Protegida({ perfil, children }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (user.perfil !== perfil) return <Navigate to="/" replace />;
  return (<><Navbar /><main className="container">{children}</main></>);
}

function Home() {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  return <Navigate to={`/${user.perfil.toLowerCase()}`} replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/aluno" element={<Protegida perfil="ALUNO"><Aluno /></Protegida>} />
      <Route path="/professor" element={<Protegida perfil="PROFESSOR"><Professor /></Protegida>} />
      <Route path="/secretaria" element={<Protegida perfil="SECRETARIA"><Secretaria /></Protegida>} />
      <Route path="*" element={<Home />} />
    </Routes>
  );
}