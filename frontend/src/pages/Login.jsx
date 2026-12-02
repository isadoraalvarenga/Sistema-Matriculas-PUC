import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext';
import puc from '../assets/puc.png';

export default function Login() {
  const { login } = useAuth();
  const nav = useNavigate();
  const [loginStr, setLogin] = useState('');
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState('');

  async function entrar(e) {
    e.preventDefault();
    setErro('');
    try {
      const u = await login(loginStr, senha);
      nav(`/${u.perfil.toLowerCase()}`);
    } catch (err) {
      setErro(err.message);
    }
  }

  return (
    <div className="login-page">
      <div className="login-imagem" style={{ backgroundImage: `url(${puc})` }} />
      <section className="login-painel">
        <form className="login-form" onSubmit={entrar}>
          <h1>Sistema de Matrículas</h1>
          <p className="muted">Acesse com seu usuário e senha</p>

          <label>Usuário</label>
          <input value={loginStr} onChange={(e) => setLogin(e.target.value)} required autoFocus />

          <label>Senha</label>
          <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required />

          {erro && <p className="erro">{erro}</p>}
          <button type="submit">Entrar</button>
        </form>
      </section>
    </div>
  );
}