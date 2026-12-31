<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { pedir } from './api.js'

const vacio = () => ({ nombre: '', categoria: '', descripcion: '', precio: '', stock: '' })

const productos = ref([])
const form = reactive(vacio())
const editando = ref(null)
const busquedaId = ref('')
const mensaje = ref(null)
const ocupado = ref(false)
const ultima = ref(null) // última instancia que respondió
const prueba = ref([])

const titulo = computed(() => (editando.value ? `Editar producto #${editando.value}` : 'Nuevo producto'))

async function llamar(metodo, ruta, cuerpo) {
  try {
    const r = await pedir(metodo, ruta, cuerpo)
    ultima.value = { ...r.instancia, metodo, ruta, estado: r.estado }
    return r
  } catch (e) {
    if (e.instancia) ultima.value = { ...e.instancia, metodo, ruta }
    throw e
  }
}

async function ejecutar(accion) {
  ocupado.value = true
  mensaje.value = null
  try {
    await accion()
  } catch (e) {
    mensaje.value = { tipo: 'error', texto: e.message }
  } finally {
    ocupado.value = false
  }
}

async function recargar() {
  productos.value = (await llamar('GET', '/productos')).datos
}

function limpiar() {
  Object.assign(form, vacio())
  editando.value = null
}

function editar(p) {
  editando.value = p.id
  Object.assign(form, { ...p, descripcion: p.descripcion ?? '' })
}

const guardar = () =>
  ejecutar(async () => {
    const { nombre, categoria, descripcion, precio, stock } = form
    const cuerpo = { nombre, categoria, descripcion, precio, stock }
    const id = editando.value
    await llamar(id ? 'PUT' : 'POST', id ? `/productos/${id}` : '/productos', cuerpo)
    limpiar()
    await recargar()
    mensaje.value = { tipo: 'ok', texto: id ? 'Producto actualizado' : 'Producto creado' }
  })

const eliminar = (p) =>
  ejecutar(async () => {
    if (!confirm(`¿Eliminar "${p.nombre}"?`)) return
    await llamar('DELETE', `/productos/${p.id}`)
    if (editando.value === p.id) limpiar()
    await recargar()
    mensaje.value = { tipo: 'ok', texto: 'Producto eliminado' }
  })

const buscar = () =>
  ejecutar(async () => {
    if (!busquedaId.value) return recargar()
    productos.value = []
    productos.value = [(await llamar('GET', `/productos/${busquedaId.value}`)).datos]
  })

const verTodos = () => ejecutar(() => { busquedaId.value = ''; return recargar() })

// Demuestra el balanceo: varias peticiones seguidas y conteo por instancia
const probarBalanceo = () =>
  ejecutar(async () => {
    const conteo = {}
    for (let i = 0; i < 12; i++) {
      const { instancia } = await llamar('GET', '/productos')
      const clave = `${instancia.hostname} (${instancia.ip})`
      conteo[clave] = (conteo[clave] ?? 0) + 1
    }
    prueba.value = Object.entries(conteo).sort()
  })

onMounted(() => ejecutar(recargar))
</script>

<template>
  <header>
    <h1>Gestión de productos</h1>
    <p v-if="ultima" class="instancia">
      Atendido por <strong>{{ ultima.hostname }}</strong> · IP {{ ultima.ip }}
      <small>{{ ultima.metodo }} {{ ultima.ruta }} {{ ultima.estado }}</small>
    </p>
  </header>

  <p v-if="mensaje" :class="['mensaje', mensaje.tipo]" role="status">{{ mensaje.texto }}</p>

  <main>
    <form class="panel" @submit.prevent="guardar">
      <h2>{{ titulo }}</h2>
      <label>Nombre <input v-model="form.nombre" required maxlength="100" /></label>
      <label>Categoría <input v-model="form.categoria" required maxlength="50" /></label>
      <label>Descripción <textarea v-model="form.descripcion" maxlength="255" rows="3" /></label>
      <div class="fila">
        <label>Precio (USD) <input v-model.number="form.precio" type="number" min="0" step="0.01" required /></label>
        <label>Stock <input v-model.number="form.stock" type="number" min="0" step="1" required /></label>
      </div>
      <div class="fila botones">
        <button :disabled="ocupado">{{ editando ? 'Guardar cambios' : 'Crear producto' }}</button>
        <button v-if="editando" type="button" class="secundario" @click="limpiar">Cancelar</button>
      </div>
    </form>

    <section class="panel">
      <form class="fila botones" @submit.prevent="buscar">
        <input v-model="busquedaId" type="number" min="1" placeholder="Buscar por ID" aria-label="ID del producto" />
        <button :disabled="ocupado">Buscar</button>
        <button type="button" class="secundario" :disabled="ocupado" @click="verTodos">Ver todos</button>
      </form>

      <div class="tabla">
        <table>
          <thead>
            <tr><th>ID</th><th>Producto</th><th>Categoría</th><th class="num">Precio</th><th class="num">Stock</th><th></th></tr>
          </thead>
          <tbody>
            <tr v-for="p in productos" :key="p.id">
              <td>{{ p.id }}</td>
              <td>{{ p.nombre }}<small>{{ p.descripcion }}</small></td>
              <td>{{ p.categoria }}</td>
              <td class="num">{{ Number(p.precio).toFixed(2) }}</td>
              <td class="num">{{ p.stock }}</td>
              <td class="acciones">
                <button class="secundario" @click="editar(p)">Editar</button>
                <button class="peligro" :disabled="ocupado" @click="eliminar(p)">Eliminar</button>
              </td>
            </tr>
            <tr v-if="!productos.length"><td colspan="6">No hay productos para mostrar.</td></tr>
          </tbody>
        </table>
      </div>
    </section>
  </main>

  <section class="panel balanceo">
    <h2>Balanceo de carga</h2>
    <button :disabled="ocupado" @click="probarBalanceo">Enviar 12 peticiones</button>
    <ul v-if="prueba.length">
      <li v-for="[nombre, veces] in prueba" :key="nombre">{{ nombre }}: <strong>{{ veces }}</strong></li>
    </ul>
  </section>
</template>
