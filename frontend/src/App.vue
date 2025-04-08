<script setup lang="ts">
import SelectAndDelete from './components/SelectAndDelete.vue';
import UploadFile from './components/UploadFile.vue';
import ImageReactions from './components/ImageReactions.vue';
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
  margin-bottom: 20px;
}

.theme-toggle {
  background-color: var(--primary-color);
  color: white;
  border: none;
  padding: 8px 12px;
  border-radius: 5px;
  cursor: pointer;
  transition: background 0.3s ease;
}

.theme-toggle:hover {
  background-color: var(--primary-hover);
}

/* Reste de vos styles existants avec les variables CSS */
.app-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.css {
  display: flex;
  flex-direction: column;
  gap: 20px;
  max-width: 8px;
  margin: 0 auto;
}

.image-container {
  display: flex;
  justify-content: center;
}

.image-container img {
  max-width: 50%;
  height: auto;
  border-radius: 10px;
  box-shadow: var(--shadow);
}

.button-group {
  display: flex;
  gap: 10px;
  justify-content: center;
  flex-wrap: wrap;
}

button {
  background-color: var(--primary-color);
  color: white;
  border: none;
  padding: 10px 15px;
  margin: 10px 5px;
  border-radius: 5px;
  cursor: pointer;
  transition: background 0.3s ease-in-out;
}

button:hover {
  background-color: var(--primary-hover);
}

select {
  width: 200px;
  padding: 8px;
  border-radius: 4px;
  border: 1px solid var(--border-color);
  margin-bottom: 10px;
  background-color: var(--card-bg);
  color: var(--text-color);
}

input[type="number"], input[type="file"] {
  padding: 10px;
  margin: 10px 0;
  border-radius: 5px;
  border: 1px solid var(--border-color);
  width: 100%;
  background-color: var(--card-bg);
  color: var(--text-color);
}

/* Styles pour la galerie */
.image-gallery {
  margin-top: 2rem;
  max-width: 800px;
  margin-left: auto;
  margin-right: auto;
}

.gallery-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 20px;
  padding: 20px;
  background-color: var(--card-bg);
  border-radius: 10px;
}

.gallery-grid img {
  width: 100%;
  height: auto;
  border-radius: 10px;
  transition: transform 0.3s ease-in-out;
  cursor: pointer;
  aspect-ratio: 1/1;
  object-fit: cover;
}

.gallery-grid img:hover {
  transform: scale(1.05);
  box-shadow: var(--shadow);
}

.gallery-grid img.selected-image {
  border: 3px solid var(--primary-color);
  box-sizing: border-box;
}

.metadata {
  background: var(--card-bg);
  padding: 20px;
  border-radius: 10px;
  box-shadow: var(--shadow);
}

.container {
  padding: 20px;
  border-radius: 10px;
  box-shadow: var(--shadow);
  background-color: var(--card-bg);
}

ul {
  list-style: none;
  padding: 0;
}

li {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: var(--card-bg);
  border-radius: 5px;
  margin-bottom: 10px;
  box-shadow: var(--shadow);
}

img {
  border-radius: 5px;
}
</style>