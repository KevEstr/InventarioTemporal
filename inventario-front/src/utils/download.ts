/** Dispara la descarga de un Blob en el navegador con el nombre indicado. */
export function descargarBlob(blob: Blob, nombreArchivo: string): void {
  const url = window.URL.createObjectURL(blob);
  const enlace = document.createElement('a');
  enlace.href = url;
  enlace.download = nombreArchivo;
  document.body.appendChild(enlace);
  enlace.click();
  enlace.remove();
  window.URL.revokeObjectURL(url);
}

/** Obtiene el nombre del archivo de la cabecera Content-Disposition, con respaldo. */
export function nombreDesdeContentDisposition(
  header: string | undefined,
  porDefecto: string,
): string {
  if (!header) {
    return porDefecto;
  }
  const match = /filename\*?=(?:UTF-8'')?"?([^";]+)"?/i.exec(header);
  return match?.[1] ? decodeURIComponent(match[1]) : porDefecto;
}
