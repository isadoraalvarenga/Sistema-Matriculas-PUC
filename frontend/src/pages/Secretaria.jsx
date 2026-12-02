import { useEffect, useState } from 'react';
import { request } from '../api';

function useLista(path) {
  const [lista, setLista] = useState([]);
  const recarregar = () => request(path).then(setLista).catch(() => {});
  useEffect(() => { recarregar(); }, [path]); // eslint-disable-line
  return [lista, recarregar];
}

function useAcao() {
  const [msg, setMsg] = useState(null);
  const executar = async (fn, ok) => {
    try { await fn(); setMsg(ok ? { tipo: 'ok', texto: ok } : null); }
    catch (e) { setMsg({ tipo: 'erro', texto: e.message }); }
  };
  return [msg, executar];
}

const Msg = ({ m }) => (m ? <p className={m.tipo === 'erro' ? 'erro' : 'ok'}>{m.texto}</p> : null);





function Usuarios() {
  const vazio = { nome: '', login: '', senha: '', perfil: 'ALUNO' };
  const [lista, recarregar] = useLista('/secretaria/usuarios');
  const [form, setForm] = useState(vazio);
  const [msg, executar] = useAcao();
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const salvar = (e) => {
    e.preventDefault();
    executar(async () => {
      await request('/secretaria/usuarios', { method: 'POST', body: form });
      setForm(vazio); recarregar();
    }, 'Usuário cadastrado!');
  };
  const remover = (id) => executar(async () => {
    await request(`/secretaria/usuarios/${id}`, { method: 'DELETE' }); recarregar();
  }, 'Usuário removido.');

  return (
    <>
      <form className="card form-linha" onSubmit={salvar}>
        <input placeholder="Nome" value={form.nome} onChange={set('nome')} required />
        <input placeholder="Login" value={form.login} onChange={set('login')} required />
        <input placeholder="Senha" type="password" value={form.senha} onChange={set('senha')} required />
        <select value={form.perfil} onChange={set('perfil')}>
          <option>ALUNO</option><option>PROFESSOR</option><option>SECRETARIA</option>
        </select>
        <button type="submit">Cadastrar</button>
      </form>
      <Msg m={msg} />
      <div className="card">
        <table>
          <thead><tr><th>Nome</th><th>Login</th><th>Perfil</th><th></th></tr></thead>
          <tbody>
            {lista.map((u) => (
              <tr key={u.id}><td>{u.nome}</td><td>{u.login}</td><td>{u.perfil}</td>
                <td><button className="btn-perigo" onClick={() => remover(u.id)}>Remover</button></td></tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}




function Cursos() {
  const [lista, recarregar] = useLista('/secretaria/cursos');
  const [form, setForm] = useState({ nome: '', creditos: 0 });
  const [msg, executar] = useAcao();

  const salvar = (e) => {
    e.preventDefault();
    executar(async () => {
      await request('/secretaria/cursos', { method: 'POST', body: { ...form, creditos: Number(form.creditos) } });
      setForm({ nome: '', creditos: 0 }); recarregar();
    }, 'Curso cadastrado!');
  };
  const remover = (id) => executar(async () => {
    await request(`/secretaria/cursos/${id}`, { method: 'DELETE' }); recarregar();
  }, 'Curso removido.');

  return (
    <>
      <form className="card form-linha" onSubmit={salvar}>
        <input placeholder="Nome do curso" value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
        <input type="number" min="1" placeholder="Créditos" value={form.creditos} onChange={(e) => setForm({ ...form, creditos: e.target.value })} required />
        <button type="submit">Cadastrar</button>
      </form>
      <Msg m={msg} />
      <div className="card">
        <table>
          <thead><tr><th>Curso</th><th>Créditos</th><th></th></tr></thead>
          <tbody>
            {lista.map((c) => (
              <tr key={c.id}><td>{c.nome}</td><td>{c.creditos}</td>
                <td><button className="btn-perigo" onClick={() => remover(c.id)}>Remover</button></td></tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}




function Disciplinas() {
  const vazio = { nome: '', codigo: '', creditos: 4, cursoId: '', professorId: '', semestre: '2026/2' };
  const [lista, recarregar] = useLista('/secretaria/disciplinas');
  const [cursos] = useLista('/secretaria/cursos');
  const [professores] = useLista('/secretaria/usuarios?perfil=PROFESSOR');
  const [form, setForm] = useState(vazio);
  const [msg, executar] = useAcao();
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const salvar = (e) => {
    e.preventDefault();
    executar(async () => {
      await request('/secretaria/disciplinas', { method: 'POST', body: { ...form, creditos: Number(form.creditos) } });
      setForm(vazio); recarregar();
    }, 'Disciplina cadastrada!');
  };
  const remover = (id) => executar(async () => {
    await request(`/secretaria/disciplinas/${id}`, { method: 'DELETE' }); recarregar();
  }, 'Disciplina removida.');

  return (
    <>
      <form className="card form-linha" onSubmit={salvar}>
        <input placeholder="Nome" value={form.nome} onChange={set('nome')} required />
        <input placeholder="Código" value={form.codigo} onChange={set('codigo')} required />
        <input type="number" min="1" placeholder="Créditos" value={form.creditos} onChange={set('creditos')} required />
        <select value={form.cursoId} onChange={set('cursoId')} required>
          <option value="">Curso...</option>
          {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
        </select>
        <select value={form.professorId} onChange={set('professorId')} required>
          <option value="">Professor...</option>
          {professores.map((p) => <option key={p.id} value={p.id}>{p.nome}</option>)}
        </select>
        <input placeholder="Semestre (2026/2)" value={form.semestre} onChange={set('semestre')} required />
        <button type="submit">Cadastrar</button>
      </form>
      <Msg m={msg} />
      <div className="card">
        <table>
          <thead><tr><th>Código</th><th>Disciplina</th><th>Professor</th><th>Semestre</th><th>Inscritos</th><th>Status</th><th>Previsão</th><th></th></tr></thead>
          <tbody>
            {lista.map((d) => (
              <tr key={d.id}>
                <td>{d.codigo}</td><td>{d.nome}</td><td>{d.professorNome}</td><td>{d.semestre}</td>
                <td>{d.inscritos}/{d.vagas}</td>
                <td><span className={`badge ${d.status}`}>{d.status}</span></td>
                <td>
                    {d.status === 'ABERTA' || d.status === 'LOTADA'
                      ? (d.inscritos >= 3
                          ? <span className="badge ATIVA">Será ativa</span>
                          : <span className="badge CANCELADA">Faltam {3 - d.inscritos}</span>)
                      : '—'}
                  </td>
                <td><button className="btn-perigo" onClick={() => remover(d.id)}>Remover</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}




function Periodos() {
  const vazio = { semestre: '', dataInicio: '', dataFim: '' };
  const [lista, recarregar] = useLista('/secretaria/periodos');
  const [form, setForm] = useState(vazio);
  const [msg, executar] = useAcao();
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const abrir = (e) => {
    e.preventDefault();
    executar(async () => {
      await request('/secretaria/periodos', { method: 'POST', body: form });
      setForm(vazio); recarregar();
    }, 'Período aberto!');
  };
  const encerrar = (id) => executar(async () => {
    await request(`/secretaria/periodos/${id}/encerrar`, { method: 'POST' }); recarregar();
  }, 'Período encerrado. Disciplinas com menos de 3 alunos foram canceladas.');

  return (
    <>
      <form className="card form-linha" onSubmit={abrir}>
        <input placeholder="Semestre (2026/2)" value={form.semestre} onChange={set('semestre')} required />
        <input type="date" value={form.dataInicio} onChange={set('dataInicio')} required />
        <input type="date" value={form.dataFim} onChange={set('dataFim')} required />
        <button type="submit">Abrir período</button>
      </form>
      <Msg m={msg} />
      <div className="card">
        <table>
          <thead><tr><th>Semestre</th><th>Início</th><th>Fim</th><th>Situação</th><th></th></tr></thead>
          <tbody>
            {lista.map((p) => (
              <tr key={p.id}>
                <td>{p.semestre}</td><td>{p.dataInicio}</td><td>{p.dataFim}</td>
                <td><span className={`badge ${p.aberto ? 'ABERTA' : 'CANCELADA'}`}>{p.aberto ? 'ABERTO' : 'ENCERRADO'}</span></td>
                <td>{p.aberto && <button className="btn-perigo" onClick={() => encerrar(p.id)}>Encerrar período</button>}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}




const ABAS = { Períodos: Periodos, Disciplinas, Cursos, Usuários: Usuarios };

export default function Secretaria() {
  const [aba, setAba] = useState('Períodos');
  const Conteudo = ABAS[aba];
  return (
    <>
      <h2>Área da Secretaria</h2>
      <div className="abas">
        {Object.keys(ABAS).map((a) => (
          <button key={a} className={a === aba ? 'ativa' : 'btn-sec'} onClick={() => setAba(a)}>{a}</button>
        ))}
      </div>
      <Conteudo />
    </>
  );
}