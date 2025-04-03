<script setup lang="ts">
async function handleLogout() {
  try {
    await fetch('http://localhost:8181/auth/logout', {
      method: 'POST'
    })
    localStorage.removeItem('simpleAuth')
    // Redirection simple sans router
    window.location.href = '/login' // Ou vers votre page de login
  } catch (error) {
    console.error("Erreur lors de la déconnexion:", error)
  }
}
</script>

<template>
  <button @click="handleLogout" class="logout-button">
    Déconnexion
  </button>
</template>

<style scoped>
.logout-button {
  background-color: #dc3545;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.logout-button:hover {
  background-color: #c82333;
}
</style>