import { createRouter, createWebHistory } from 'vue-router';  // Vue 3 utilise createRouter et createWebHistory
import type { RouteRecordRaw } from 'vue-router';
import Home from '@/components/Home.vue';
import Login from '@/components/Login.vue';
import Register from '@/components/Register.vue';
import BoardAdmin from '@/components/BoardAdmin.vue';
import BoardModerator from '@/components/BoardModerator.vue';
import BoardUser from '@/components/BoardUser.vue';

// Déclaration des routes avec une syntaxe correcte en TypeScript
const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    name: 'home',
    component: Home
  },
  {
    path: '/home',
    component: Home
  },
  {
    path: '/login',
    component: Login
  },
  {
    path: '/register',
    component: Register
  },
  {
    path: '/admin',
    name: 'admin',
    component: BoardAdmin
  },
  {
    path: '/mod',
    name: 'moderator',
    component: BoardModerator
  },
  {
    path: '/user',
    name: 'user',
    component: BoardUser
  }
];

// Crée un router Vue 3 avec le mode historique
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),  // Utilisation de `createWebHistory` pour Vue 3
  routes
});

export default router;