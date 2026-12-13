import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AuthShell } from './AuthShell';
import { AuthField, BuildingIcon, MailIcon, PasswordField, UserIcon } from './AuthField';
import { Button } from '../../components/ui/Button';
import { useAuth } from '../../auth/AuthContext';
import { getErrorMessage } from '../../services/api';

export function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [nombres, setNombres] = useState('');
  const [apellidos, setApellidos] = useState('');
  const [facultad, setFacultad] = useState('');
  const [departamento, setDepartamento] = useState('');
  const [correo, setCorreo] = useState('');
  const [password, setPassword] = useState('');
  const [confirmar, setConfirmar] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [enviando, setEnviando] = useState(false);

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setError(null);

    if (password.length < 8) {
      setError('La contraseña debe tener al menos 8 caracteres.');
      return;
    }
    if (password !== confirmar) {
      setError('Las contraseñas no coinciden.');
      return;
    }

    setEnviando(true);
    try {
      await register({
        nombres: nombres.trim(),
        apellidos: apellidos.trim(),
        facultad: facultad.trim(),
        departamento: departamento.trim(),
        correo: correo.trim(),
        password,
      });
      navigate('/', { replace: true });
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setEnviando(false);
    }
  };

  return (
    <AuthShell titulo="Crear cuenta" subtitulo="Regístrese con sus datos institucionales." ancho="max-w-xl">
      <form onSubmit={onSubmit} className="space-y-4" noValidate>
        {error && (
          <p className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
            {error}
          </p>
        )}
        <div className="grid grid-cols-2 gap-4">
          <AuthField
            label="Nombres"
            name="nombres"
            icon={<UserIcon />}
            required
            value={nombres}
            onChange={(e) => setNombres(e.target.value)}
            placeholder="Juan"
          />
          <AuthField
            label="Apellidos"
            name="apellidos"
            icon={<UserIcon />}
            required
            value={apellidos}
            onChange={(e) => setApellidos(e.target.value)}
            placeholder="Pérez"
          />
        </div>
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
        <div className="grid grid-cols-2 gap-4">
          <AuthField
            label="Facultad"
            name="facultad"
            icon={<BuildingIcon />}
            required
            value={facultad}
            onChange={(e) => setFacultad(e.target.value)}
            placeholder="Facultad de Ingeniería"
          />
          <AuthField
            label="Departamento"
            name="departamento"
            icon={<BuildingIcon />}
            required
            value={departamento}
            onChange={(e) => setDepartamento(e.target.value)}
            placeholder="Decanatura"
          />
        </div>
        <div className="grid grid-cols-2 gap-4">
          <PasswordField
            label="Contraseña"
            name="password"
            autoComplete="new-password"
            required
            hint="Mínimo 8 caracteres."
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="••••••••"
          />
          <PasswordField
            label="Confirmar contraseña"
            name="confirmar"
            autoComplete="new-password"
            required
            value={confirmar}
            onChange={(e) => setConfirmar(e.target.value)}
            placeholder="••••••••"
          />
        </div>
        <Button type="submit" size="lg" className="w-full" loading={enviando}>
          Crear cuenta
        </Button>
      </form>

      <p className="mt-6 text-center text-base text-ink-500">
        ¿Ya tiene cuenta?{' '}
        <Link to="/login" className="font-semibold text-udea-700 hover:underline">
          Inicie sesión
        </Link>
      </p>
    </AuthShell>
  );
}
