<script setup lang="ts">
import { ref, onMounted } from 'vue';

const username = ref('');

onMounted(() => {
  const storedUsername = localStorage.getItem('username');
  if (storedUsername) {
    username.value = storedUsername;
  }
});

async function handleLogout() {
  const token = localStorage.getItem('simpleAuth');
  const currentUsername = localStorage.getItem('username');

  if (!token || !currentUsername) {
    cleanAndRedirect();
    return;
  }

  try {
    //envoi requete logout
    const response = await fetch('http://localhost:8181/auth/logout', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        username: currentUsername
      })
    });

    if (!response.ok) {
      throw new Error('Échec de la déconnexion côté serveur');
    }

    cleanAndRedirect();
  } catch (error) {
    console.error("Erreur lors de la déconnexion:", error);
    // si erreur on nettoie tout
    cleanAndRedirect();
  }
}

function cleanAndRedirect() {
  //on clean le cote client et on redirige
  localStorage.removeItem('simpleAuth');
  localStorage.removeItem('username');
  window.location.href = '/login';
}
</script>

<template>
  <div v-if="username" class="user-info">
    Connecté en tant que : <span class="username">{{ username }}</span>
  </div>
  <button @click="handleLogout" class="logout-button">
    Déconnexion
  </button>
</template>

<style scoped>
.user-info {
  margin-right: 1rem;
  color: var(--text-color);
}

.username {
  font-weight: bold;
  color: var(--primary-color);
}

.logout-button {
  background-color: var(--danger-color);
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.logout-button:hover {
  background-color: var(--danger-hover);
}
</style>