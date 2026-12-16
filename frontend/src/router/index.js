import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import CatalogoView from '../views/public/CatalogoView.vue'
import DetalleProductoView from '../views/public/DetalleProductoView.vue'
import SolicitudView from '../views/public/SolicitudView.vue'
import RastreoView from '../views/public/RastreoView.vue'
import LoginView from '../views/LoginView.vue'
import BandejaView from '../views/panel/BandejaView.vue'
import SolicitudDetalleView from '../views/panel/SolicitudDetalleView.vue'
import TallerView from '../views/panel/TallerView.vue'
import InstalacionesView from '../views/panel/InstalacionesView.vue'
import TrabajadoresView from '../views/admin/TrabajadoresView.vue'
import GestionCatalogoView from '../views/panel/GestionCatalogoView.vue'
import ClientesView from '../views/panel/ClientesView.vue'
import HistorialView from '../views/panel/HistorialView.vue'

const COMERCIAL = ['ADMINISTRADOR', 'COMERCIALIZACION']
const TALLER = ['ADMINISTRADOR', 'FABRICACION']
const INSTALADORES = ['ADMINISTRADOR', 'INSTALACION']

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'catalogo', component: CatalogoView },
    { path: '/producto/:id', name: 'producto', component: DetalleProductoView, props: true },
    { path: '/solicitud', name: 'solicitud', component: SolicitudView },
    { path: '/rastreo/:codigo?', name: 'rastreo', component: RastreoView, props: true },
    { path: '/login', name: 'login', component: LoginView },
    { path: '/panel', name: 'panel', component: BandejaView,
      meta: { requiereAuth: true, roles: COMERCIAL } },
    { path: '/panel/solicitudes/:id', name: 'panel-solicitud', component: SolicitudDetalleView,
      props: true, meta: { requiereAuth: true, roles: COMERCIAL } },
    { path: '/taller', name: 'taller', component: TallerView,
      meta: { requiereAuth: true, roles: TALLER } },
    { path: '/instalaciones', name: 'instalaciones', component: InstalacionesView,
      meta: { requiereAuth: true, roles: INSTALADORES } },
    { path: '/admin/trabajadores', name: 'trabajadores', component: TrabajadoresView,
      meta: { requiereAuth: true, roles: ['ADMINISTRADOR'] } },
    { path: '/panel/catalogo', name: 'gestion-catalogo', component: GestionCatalogoView,
    meta: { requiereAuth: true, roles: COMERCIAL } },
    { path: '/panel/clientes', name: 'clientes', component: ClientesView,
      meta: { requiereAuth: true, roles: COMERCIAL } },
    { path: '/panel/historial', name: 'historial', component: HistorialView,
      meta: { requiereAuth: true, roles: COMERCIAL } },
  ],
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiereAuth && !auth.logueado) return { name: 'login' }
  if (to.meta.roles && !to.meta.roles.includes(auth.usuario?.rol)) return { name: 'catalogo' }
})

export default router