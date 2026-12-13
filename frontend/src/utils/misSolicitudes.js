const KEY = 'yepeto_solicitudes'

export function obtenerCodigos() {
  try {
    return JSON.parse(localStorage.getItem(KEY)) || []
  } catch {
    return []
  }
}

export function guardarCodigo(codigo, mueble) {
  try {
    const lista = obtenerCodigos().filter((c) => c.codigo !== codigo)
    lista.unshift({ codigo, mueble, fecha: new Date().toISOString() })
    localStorage.setItem(KEY, JSON.stringify(lista.slice(0, 10)))
  } catch {
    // si el navegador bloquea el almacenamiento, no pasa nada
  }
}