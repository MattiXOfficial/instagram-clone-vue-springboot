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
  <div class="user-block">
    <div class="user-info">
      <span class="user-icon">👤</span>
      <span class="username">{{ username }}</span>
    </div>
    <button @click="handleLogout" class="logout-button">
      Déconnexion
    </button>
  </div>
</template>

<style scoped>
.user-block {
  background-color: var(--background-secondary);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 12px 15px;
  margin: 10px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: fit-content;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.dark .user-block {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-icon {
  font-size: 1.2em;
}

.username {
  font-weight: 600;
  color: var(--text-color);
  font-size: 0.95em;
}

.logout-button {
  background-color: var(--danger-color);
  color: white;
  border: none;
  padding: 8px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  width: 100%;
  font-size: 0.9em;
}

.logout-button:hover {
  background-color: #c82333;
  transform: translateY(-1px);
}
</style>