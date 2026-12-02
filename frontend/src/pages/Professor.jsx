import { useEffect, useState } from 'react';
import { request } from '../api';

export default function Professor() {
  const [disciplinas, setDisciplinas] = useState([]);
  const [selecionada, setSelecionada] = useState(null);
  const [alunos, setAlunos] = useState([]);
  const [erro, setErro] = useState('');

  useEffect(() => {
    request('/professor/disciplinas').then(setDisciplinas).catch((e) => setErro(e.message));
  }, []);

  async function verAlunos(d) {
    setSelecionada(d);
    try { setAlunos(await request(`/professor/disciplinas/${d.id}/alunos`)); setErro(''); }
    catch (e) { setErro(e.message); }
  }

  return (
    <>
      <h2>Área do Professor</h2>
      {erro && <p className="erro">{erro}</p>}

      <div className="card">
        <h3>Minhas disciplinas</h3>
        <table>
          <thead><tr><th>Código</th><th>Disciplina</th><th>Semestre</th><th>Inscritos</th><th>Status</th><th></th></tr></thead>
          <tbody>
            {disciplinas.map((d) => (
              <tr key={d.id}>
                <td>{d.codigo}</td><td>{d.nome}</td><td>{d.semestre}</td><td>{d.inscritos}/{d.vagas}</td>
                <td><span className={`badge ${d.status}`}>{d.status}</span></td>
                <td><button onClick={() => verAlunos(d)}>Ver alunos</button></td>
              </tr>
            ))}
            {disciplinas.length === 0 && <tr><td colSpan="6" className="muted">Nenhuma disciplina atribuída.</td></tr>}
          </tbody>
        </table>
      </div>

      {selecionada && (
        <div className="card">
          <h3>Alunos matriculados em {selecionada.nome}</h3>
          <table>
            <thead><tr><th>Nome</th><th>Login</th><th>Tipo</th></tr></thead>
            <tbody>
              {alunos.map((a) => (<tr key={a.id}><td>{a.nome}</td><td>{a.login}</td><td>{a.tipo}</td></tr>))}
              {alunos.length === 0 && <tr><td colSpan="3" className="muted">Nenhum aluno matriculado.</td></tr>}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}