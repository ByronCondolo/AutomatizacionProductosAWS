// Rutas relativas: Apache sirve el front y reenvía /productos a la API
export async function pedir(metodo, ruta, cuerpo) {
  const res = await fetch(ruta, {
    method: metodo,
    headers: { Accept: 'application/json', ...(cuerpo && { 'Content-Type': 'application/json' }) },
    body: cuerpo ? JSON.stringify(cuerpo) : undefined,
    cache: 'no-store',
  })
  const json = await res.json().catch(() => null)
  if (!res.ok || !json) {
    const detalle = json?.detalles?.join(' · ')
    const error = new Error([json?.error ?? `Error HTTP ${res.status}`, detalle].filter(Boolean).join(': '))
    error.instancia = json?.instancia
    throw error
  }
  return { estado: res.status, ...json }
}
