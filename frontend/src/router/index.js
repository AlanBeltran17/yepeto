import { createRouter, createWebHistory } from 'vue-router'
import CatalogoView from '../views/public/CatalogoView.vue'
import DetalleProductoView from '../views/public/DetalleProductoView.vue'

export default createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'catalogo', component: CatalogoView },
    { path: '/producto/:id', name: 'producto', component: DetalleProductoView, props: true },
  ],
})