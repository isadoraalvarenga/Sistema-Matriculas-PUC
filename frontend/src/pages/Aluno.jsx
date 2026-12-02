import { useEffect, useState } from 'react';
import { request } from '../api';

export default function Aluno() {
  const [periodo, setPeriodo] = useState(null);
  const [disciplinas, setDisciplinas] = useState([]);
  const [matriculas, setMatriculas] = useState([]);
  const [cobrancas, setCobrancas] = useState([]);
  const [msg, setMsg] = useState(null);

  async function carregar() {
    try {
      const [p, d, m, c] = await Promise.all([
        request('/aluno/periodo'),
        request('/aluno/disciplinas'),
        request('/aluno/matriculas'),
        request('/aluno/cobrancas'),
      ]);
      setPeriodo(p); setDisciplinas(d); setMatriculas(m); setCobrancas(c);
    } catch (e) {
      setMsg({ tipo: 'erro', texto: e.message });
    }
  }

  useEffect(() => { carregar(); }, []);

  async function acao(fn, ok) {
    try { await fn(); setMsg({ tipo: 'ok', texto: ok }); }
    catch (e) { setMsg({ tipo: 'erro', texto: e.message }); }
    carregar();
  }

  const matricular = (id, tipo) =>
    acao(() => request('/aluno/matriculas', { method: 'POST', body: { disciplinaId: id, tipo } }), 'Matrícula realizada!');
  const cancelar = (id) =>
    acao(() => request(`/aluno/matriculas/${id}`, { method: 'DELETE' }), 'Matrícula cancelada.');

  const confirmadas = matriculas.filter((m) => m.status === 'CONFIRMADA');
  const qtd = (t) => confirmadas.filter((m) => m.tipo === t).length;
  const jaMatriculado = (id) => confirmadas.some((m) => m.disciplinaId === id);

  return (
    <>
      <h2>Área do Aluno</h2>
      {msg && <p className={msg.tipo === 'erro' ? 'erro' : 'ok'}>{msg.texto}</p>}

      <div className="card">
        {periodo
          ? <p>📅 Período de matrículas <b>aberto</b> — semestre <b>{periodo.semestre}</b></p>
          : <p>🔒 Não há período de matrículas aberto no momento.</p>}
        <p className="muted">Obrigatórias: {qtd('OBRIGATORIA')}/4 · Optativas: {qtd('OPTATIVA')}/2</p>
      </div>

      <div className="grid-aluno">
        <div className="card">
          <h3>Disciplinas disponíveis</h3>
          <table>
            <thead><tr><th>Código</th><th>Disciplina</th><th>Professor</th><th>Créditos</th><th>Vagas</th><th>Status</th><th>Matricular</th></tr></thead>
            <tbody>
              {disciplinas.map((d) => (
                <tr key={d.id}>
                  <td>{d.codigo}</td><td>{d.nome}</td><td>{d.professorNome}</td><td>{d.creditos}</td>
                  <td>{d.inscritos}/{d.vagas}</td>
                  <td><span className={`badge ${d.status}`}>{d.status}</span></td>
                  <td className="acoes">
                    {jaMatriculado(d.id) ? <span className="muted">Matriculado</span> : (
                      <>
                        <button disabled={d.status !== 'ABERTA'} onClick={() => matricular(d.id, 'OBRIGATORIA')}>Obrigatória</button>
                        <button className="btn-sec" disabled={d.status !== 'ABERTA'} onClick={() => matricular(d.id, 'OPTATIVA')}>Optativa</button>
                      </>
                    )}
                  </td>
                </tr>
              ))}
              {disciplinas.length === 0 && <tr><td colSpan="7" className="muted">Nenhuma disciplina disponível.</td></tr>}
            </tbody>
          </table>
        </div>

        <div>
          <div className="card">
            <h3>Minhas matrículas</h3>
            <table>
  <thead><tr><th>Disciplina</th><th>Status</th><th></th></tr></thead>
  <tbody>
    {matriculas.map((m) => (
      <tr key={m.id}>
        <td>
          {m.disciplinaNome}
          <br />
          <span className="muted">
            {m.tipo === 'OBRIGATORIA' ? 'Obrigatória' : 'Optativa'} · {m.semestre}
          </span>
        </td>
        <td><span className={`badge ${m.status}`}>{m.status}</span></td>
        <td className="acoes">
          {m.status === 'CONFIRMADA' && periodo && (
            <button className="btn-perigo" onClick={() => cancelar(m.id)}>Cancelar</button>
          )}
        </td>
      </tr>
    ))}
    {matriculas.length === 0 && <tr><td colSpan="3" className="muted">Você ainda não possui matrículas.</td></tr>}
  </tbody>
</table>
          </div>

          <div className="card">
            <h3>💰 Cobrança</h3>
            <table>
              <thead><tr><th>Semestre</th><th>Valor total</th><th>Status</th></tr></thead>
              <tbody>
                {cobrancas.map((c) => (
                  <tr key={c.id}><td>{c.semestre}</td><td>R$ {c.valorTotal.toFixed(2)}</td><td>{c.status}</td></tr>
                ))}
                {cobrancas.length === 0 && <tr><td colSpan="3" className="muted">Sem cobranças.</td></tr>}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </>
  );
}