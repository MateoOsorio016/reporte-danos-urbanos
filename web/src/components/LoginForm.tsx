import { useState, type FormEvent } from 'react';
import { useAuth } from '../auth/AuthContext';

export function LoginForm() {
  const { login, aviso } = useAuth();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [sending, setSending] = useState(false);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setSending(true);
    try {
      await login(username.trim(), password);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'No fue posible iniciar sesión.');
      setSending(false);
    }
  }

  return (
    <div className="login-page">
      <section className="login-portada" aria-hidden="true">
        <span className="login-marca">Daños urbanos</span>
        <p>Reportes ciudadanos de huecos, luminarias y andenes, con foto, ubicación y seguimiento de cada caso.</p>
        <div className="login-via" />
      </section>
      <form className="login" onSubmit={handleSubmit} aria-label="Iniciar sesión">
        <h1>Iniciar sesión</h1>
        <p className="login-subtitle">Entra con tu usuario o correo para ver los reportes.</p>
        {aviso && <p className="login-warning" role="status">{aviso}</p>}
        <label>
          Usuario o correo
          <input
            data-testid="login-username"
            autoComplete="username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
          />
        </label>
        <label>
          Contraseña
          <input
            data-testid="login-password"
            type="password"
            autoComplete="current-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
        </label>
        {error && <p className="login-error" role="alert">{error}</p>}
        <button type="submit" data-testid="login-submit" disabled={sending}>
          {sending ? 'Ingresando…' : 'Ingresar'}
        </button>
      </form>
    </div>
  );
}
