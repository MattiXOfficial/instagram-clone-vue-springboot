<template>
  <LoginForm v-if="!isAuthenticated" @login-success="handleLoginSuccess" />
  <div v-else class="app-content">
    <div class="app-header">
      <div class="header-left">
        <LogoutButton />
      </div>
      <div class="header-right">
        <div class="theme-container">
          <span v-if="darkMode" class="theme-indicator">Mode Sombre</span>
          <span v-else class="theme-indicator">Mode Clair</span>
          <button @click="toggleDarkMode" class="theme-toggle">
            {{ darkMode ? '☀️ Light' : '🌙 Dark' }}
          </button>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="left-section">
        <UploadFile />
        <SelectAndDelete @update-selected-image="updateSelectedImage" class="wide-select-delete" />
        <Compatibility :selectedImage="selectedImage" />
      </div>

      <div class="right-section">
        <ImageReactions :images="images" :selectedImageId="selectedImage" class="expanded-comments" />
      </div>
    </div>
  </div>
</template>


<script setup lang="ts">
import SelectAndDelete from './components/SelectAndDelete.vue';
import UploadFile from './components/UploadFile.vue';
import ImageReactions from './components/ImageReactions.vue';
import Compatibility from './components/Compatibility.vue';
import { onMounted, ref } from 'vue';
import type { Image } from './http-api';
import LoginForm from './components/LoginForm.vue';
import LogoutButton from './components/LogoutButton.vue';
import ImageGenerator_OpenAI from './components/ImageGenerator_OpenAI.vue';
import ImageGenerator_Gemini from './components/ImageGenerator_Gemini.vue';

const isAuthenticated = ref(false);
const darkMode = ref(false); // nouvel état pour le dark mode stocker dans localstorage

onMounted(async () => {
  const token = localStorage.getItem('simpleAuth');
  const username = localStorage.getItem('username');
  
  if (token && username) {
    try {
      //url pour gerer si token valide en linkant user et token pour verifier dans la map du serveur
      const response = await fetch(
        `http://localhost:8181/auth/validate-token?username=${encodeURIComponent(username)}&token=${encodeURIComponent(token)}`
      );
      
      isAuthenticated.value = response.ok;
      
      if (!response.ok) {
        localStorage.removeItem('simpleAuth');
        localStorage.removeItem('username');
      }
    } catch (error) {
      isAuthenticated.value = false;
      localStorage.removeItem('simpleAuth');
      localStorage.removeItem('username');
    }
  } else {
    isAuthenticated.value = false;
  }
  
  darkMode.value = localStorage.getItem('darkMode') === 'true';
  updateTheme();
});

function handleLoginSuccess() {
  isAuthenticated.value = true;
}
const selectedImage = ref<number | null>(null);
const images = ref<Image[]>([]);

function updateSelectedImage(imageId: number | null) {
  console.log("Nouvelle image sélectionnée:", imageId);
  selectedImage.value = imageId;
}

// fonction pour basculer entre dark/light mode
function toggleDarkMode() {
  darkMode.value = !darkMode.value;
  localStorage.setItem('darkMode', darkMode.value.toString());
  updateTheme();
}

// appliqeu le theme
function updateTheme() {
  if (darkMode.value) {
    document.documentElement.classList.add('dark');
  } else {
    document.documentElement.classList.remove('dark');
  }
}
</script>

<template>
  <LoginForm v-if="!isAuthenticated" @login-success="handleLoginSuccess" />
  <div v-else class="app-content">
    <div class="header-controls">
      <LogoutButton />
      <button @click="toggleDarkMode" class="theme-toggle">
        {{ darkMode ? '☀️ Light Mode' : '🌙 Dark Mode' }}
      </button>
    </div>
    <SelectAndDelete @update-selected-image="updateSelectedImage" />
    <UploadFile />
    <ImageReactions :images="images" :selectedImageId="selectedImage" />
    <hr>
    <ImageGenerator_Gemini/>
    <hr>
    <ImageGenerator_OpenAI/>
  </div>
</template>

<style>
:root {
  --bg-color: #f4f4f4;
  --text-color: #333;
  --card-bg: white;
  --border-color: #ccc;
  --primary-color: #007bff;
  --primary-hover: #0056b3;
  --shadow: 0px 4px 10px rgba(0, 0, 0, 0.1);
  --danger-color: #dc3545;
  --danger-hover: #c82333;
  --success-color: #28a745;
  --success-hover: #218838;
  --info-color: #17a2b8;
  --info-hover: #138496;
}

.dark {
  --bg-color: #1a1a1a;
  --text-color: #f0f0f0;
  --card-bg: #2d2d2d;
  --border-color: #444;
  --primary-color: #4a90e2;
  --primary-hover: #3a7bc8;
  --shadow: 0px 4px 10px rgba(0, 0, 0, 0.3);
  --danger-color: #e63946;
  --danger-hover: #d90429;
  --success-color: #2a9d8f;
  --success-hover: #21867a;
  --info-color: #4cc9f0;
  --info-hover: #3aa8d8;
}

body {
  font-family: 'Arial', sans-serif;
  background-color: var(--bg-color);
  margin: 0;
  padding: 0;
  color: var(--text-color);
  transition: background-color 0.3s ease, color 0.3s ease;
}

.header-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
}

.header-left, .header-right {
  display: flex;
  align-items: center;
}

.header-left {
  margin-left: 20px;
}

.header-right {
  margin-right: 20px;
}

/* Ajustez le contenu principal pour compenser le header fixe */
.main-content {
  margin-top: 80px; /* Hauteur du header + marge */
}

.app-content {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  justify-content: center;
  align-items: center;
}

.main-content {
  display: flex;
  justify-content: center;
  align-items: flex-start;
  width: 90%;
  max-width: 1400px;
  gap: 40px;
}

.left-section {
  flex: 3;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  background: var(--background-secondary); 
  border-radius: 10px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
  width: 100%;
}

.right-section {
  flex: 1.2;
  min-width: 250px;
  max-width: 450px;
  width: 100%;
  height: auto;
  padding: 40px;
  background: var(--background-secondary); 
  border-radius: 10px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
  color: var(--text-light); 
  border: 1px solid var(--border-color);

  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}
</style>