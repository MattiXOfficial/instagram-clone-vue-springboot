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

        <div class="ai-container">
          <ImageGenerator_Gemini/>
          <ImageGenerator_OpenAI/>
        </div>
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
import { onMounted, ref } from 'vue';
import type { Image } from './http-api';
import LoginForm from './components/LoginForm.vue';
import LogoutButton from './components/LogoutButton.vue';
import ImageGenerator_OpenAI from './components/ImageGenerator_OpenAI.vue';
import ImageGenerator_Gemini from './components/ImageGenerator_Gemini.vue';
import Compatibility from './components/Compatibility.vue';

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


<style scoped>

.app-header {
  width: 100%;
  padding: 15px;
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

.main-content {
  margin-top: 80px;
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

