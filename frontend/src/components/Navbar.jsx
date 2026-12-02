import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext';
import puc from '../assets/puc.png';

export default function Navbar() {
  const { user, logout, atualizarNome } = useAuth();
  const nav = useNavigate();
  const [editando, setEditando] = useState(false);
  const [nome, setNome] = useState('');
  const [erro, setErro] = useState('');

  function sair() {
    logout();
    nav('/login');
  }

  function abrirEdicao() {
    document.activeElement?.blur(); // fecha o menu
    setNome(user.nome);
    setErro('');
    setEditando(true);
  }

  async function salvar(e) {
    e.preventDefault();
    try {
      await atualizarNome(nome);
      setEditando(false);
    } catch (err) {
      setErro(err.message);
    }
  }

  return (
    <>
      <header className="nav">
        <div className="nav-esq">
          <span className="nav-nome">{user.nome}</span>
          <span className="nav-perfil">{user.perfil}</span>
        </div>

        <div className="nav-centro">
          <strong>Sistema de Matrículas PUC</strong>
          <img src={puc} alt="PUC Minas" className="nav-logo" />
        </div>

        <div className="nav-dir">
          <div className="perfil-wrap">
            <button className="avatar" aria-label="Menu do perfil">
              <svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor">
                <circle cx="12" cy="8" r="4" />
                <path d="M4 21c0-4.4 3.6-8 8-8s8 3.6 8 8z" />
              </svg>
            </button>
            <div className="perfil-menu">
              <div className="perfil-caixa">
                <button onClick={abrirEdicao}>✏️ Alterar nome</button>
                <button onClick={sair}>🚪 Sair</button>
              </div>
            </div>
          </div>
        </div>
      </header>

      {editando && (
        <div className="modal-fundo" onClick={() => setEditando(false)}>
          <form className="card modal" onClick={(e) => e.stopPropagation()} onSubmit={salvar}>
            <h3>Alterar nome</h3>
            <input value={nome} onChange={(e) => setNome(e.target.value)} required autoFocus />
            {erro && <p className="erro">{erro}</p>}
            <div className="modal-acoes">
              <button type="button" className="btn-sec" onClick={() => setEditando(false)}>Cancelar</button>
              <button type="submit">Salvar</button>
            </div>
          </form>
        </div>
      )}
    </>
  );
}