function normalizar(valor: string) {
  return valor.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();
}

export function coincide(consulta: string, ...campos: (string | undefined | null)[]) {
  return normalizar(campos.filter(Boolean).join(' ')).includes(normalizar(consulta));
}

export function iniciales(nombre: string) {
  return nombre.trim().split(/\s+/).slice(0, 2).map(parte => parte.charAt(0)).join('').toUpperCase();
}
