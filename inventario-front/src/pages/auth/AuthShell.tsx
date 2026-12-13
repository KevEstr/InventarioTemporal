import type { ReactNode } from 'react';

/**
 * Marco visual de las pantallas de autenticación: fondo con imagen institucional
 * desvanecida, y tarjeta de formulario centrada sobre ella. Sin corte brusco.
 */
export function AuthShell({
  titulo,
  subtitulo,
  children,
  ancho = 'max-w-md',
}: {
  titulo: string;
  subtitulo: string;
  children: ReactNode;
  ancho?: string;
}) {
  return (
    <div className="relative flex min-h-screen items-start justify-center px-4 pt-6 pb-6">
      {/* Imagen de fondo a pantalla completa con overlay verde suave */}
      <img
        src={`${import.meta.env.BASE_URL}udea.jpg`}
        alt=""
        aria-hidden="true"
        className="absolute inset-0 h-full w-full object-cover object-top"
      />
      <div className="absolute inset-0 bg-udea-900/60 backdrop-blur-[2px]" />

      {/* Contenido centrado */}
      <div className={`relative z-10 w-full ${ancho}`}>
        {/* Logo y título encima de la tarjeta */}
        <div className="mb-8 text-center">
          <img
            src={`${import.meta.env.BASE_URL}escuela-idiomas_01.png`}
            alt="Universidad de Antioquia"
            className="mx-auto h-14"
          />
          <h1 className="mt-2 text-2xl font-bold text-white drop-shadow">
            Sistema de Inventarios
          </h1>
        </div>

        {/* Tarjeta del formulario */}
        <div className="rounded-2xl border border-white/20 bg-white/95 px-8 py-6 shadow-2xl backdrop-blur-sm">
          <h2 className="text-2xl font-bold text-ink-900">{titulo}</h2>
          <p className="mt-1 text-base text-ink-500">{subtitulo}</p>
          <div className="mt-5">{children}</div>
        </div>
      </div>
    </div>
  );
}
