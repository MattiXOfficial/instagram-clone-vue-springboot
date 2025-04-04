<script setup lang="ts">
import { ref } from 'vue';


const username = ref('');
const password = ref('');
const isLogin = ref(true);
const message = ref('');
async function submitAuth() {
  const endpoint = isLogin.value ? '/auth/login' : '/auth/register';
  
  try {
    const response = await fetch(`http://localhost:8181${endpoint}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      body: new URLSearchParams({
        username: username.value,
        password: password.value
      })
    });

    const data = await response.json(); // Essaye toujours de parser en JSON
    
    if (!response.ok) {
      throw new Error(data.error || data.message || "Erreur inconnue");
    }
    
    // Gestion réussite
    message.value = data.message;
    
    if (isLogin.value && response.ok) {
      localStorage.setItem('simpleAuth', data.authToken || 'true');
      localStorage.setItem('username', username.value);
      window.location.href = '/';
    }
  } catch (error) {
    if (error instanceof SyntaxError) {
      // Si le parse JSON échoue, c'est que le backend a renvoyé du texte brut
      message.value = "Erreur de format - le serveur a répondu avec du texte brut";
    } else if (error instanceof Error) {
      message.value = error.message;
    } else {
      message.value = "Erreur inconnue";
    }
  }
}
</script>

<template>
  <div class="auth-container">
    <h2>{{ isLogin ? 'Connexion' : 'Inscription' }}</h2>
    <form @submit.prevent="submitAuth">
      <input v-model="username" placeholder="Nom d'utilisateur" required>
      <input v-model="password" type="password" placeholder="Mot de passe" required>
      <button type="submit">{{ isLogin ? 'Se connecter' : 'S\'inscrire' }}</button>
    </form>
    <p>{{ message }}</p>
    <button @click="isLogin = !isLogin">
      {{ isLogin ? 'Créer un compte' : 'Déjà un compte ?' }}
    </button>
  </div>
</template>

<style scoped>
.auth-container {
  max-width: 300px;
  margin: 2rem auto;
  padding: 1rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

input {
  display: block;
  width: 100%;
  margin: 0.5rem 0;
  padding: 0.5rem;
}
</style>