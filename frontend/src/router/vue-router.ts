import { createRouter, createWebHistory } from 'vue-router';
import Login from '../components/Login.vue';
import Register from '../components/Register.vue';
import Home from '../App.vue'; //page accueil

const routes = [
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  { path: '/', component: Home, meta: {requiresAuth: true} }, 
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to, _, next) => {
  const isconnect = !!localStorage.getItem('token');

  if (to.meta.requiresAuth && !isconnect) {
    if (to.path !== '/login') {
      next('/login');
    } else {
      next();
    }
  } else if (isconnect && (to.path === '/login' || to.path === '/register')) {
    next('/'); // ✅ Redirige un utilisateur connecté qui essaie d'aller sur login/register
  } else {
    next();
  }
});


console.log("token:",localStorage.getItem('token'));
export default router;
