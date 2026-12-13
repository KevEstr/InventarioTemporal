import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AuthShell } from './AuthShell';
import { AuthField, MailIcon, PasswordField } from './AuthField';
import { Button } from '../../components/ui/Button';
import { useAuth } from '../../auth/AuthContext';
import { getErrorMessage } from '../../services/api';

export function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [correo, setCorreo] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);
    setEnviando(true);
    try {
      await login({ correo: correo.trim(), password });
      navigate('/', { replace: true });
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setEnviando(false);
    }
  };

  return (
    <AuthShell titulo="Iniciar sesión" subtitulo="Ingrese con su correo institucional.">
      <form onSubmit={onSubmit} className="space-y-6" noValidate>
        {error && (
          <p className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
            {error}
          </p>
        )}
        <AuthField
          label="Correo institucional"
          type="email"
          name="correo"
          icon={<MailIcon />}
          autoComplete="email"
          required
          value={correo}
          onChange={(e) => setCorreo(e.target.value)}
          placeholder="nombre@udea.edu.co"
        />
        <PasswordField
          label="Contraseña"
          name="password"
          autoComplete="current-password"
          required
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          placeholder="••••••••"
        />
        <Button type="submit" size="lg" className="mt-2 w-full" loading={enviando}>
          Entrar
        </Button>
      </form>

      <p className="mt-8 text-center text-base text-ink-500">
        ¿No tiene cuenta?{' '}
        <Link to="/register" className="font-semibold text-udea-700 hover:underline">
          Regístrese
        </Link>
      </p>
    </AuthShell>
  );
}
