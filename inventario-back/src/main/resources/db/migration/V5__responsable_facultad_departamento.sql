-- Datos institucionales del responsable capturados en el registro: facultad y
-- departamento, usados para llenar la dependencia en los documentos de traslado y
-- reintegro.

ALTER TABLE responsable ADD COLUMN facultad VARCHAR(150);
ALTER TABLE responsable ADD COLUMN departamento VARCHAR(150);
