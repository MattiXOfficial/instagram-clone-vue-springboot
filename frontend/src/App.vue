<template>
  <LoginForm v-if="!isAuthenticated" @login-success="handleLoginSuccess" />
  <div v-else class="app-content">
    <div class="app-header">
      <LogoutButton />
      <div class="theme-container">
        <span v-if="darkMode" class="theme-indicator">Mode Sombre</span>
        <span v-else class="theme-indicator">Mode Clair</span>
        <button @click="toggleDarkMode" class="theme-toggle">
          {{ darkMode ? '☀️ Light' : '🌙 Dark' }}
        </button>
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

const isAuthenticated = ref(false);
const darkMode = ref(false);

onMounted(() => {
  isAuthenticated.value = localStorage.getItem('simpleAuth') === 'true';
  darkMode.value = localStorage.getItem('darkMode') === 'true';
  updateTheme();
});

function handleLoginSuccess() {
  isAuthenticated.value = true;
  localStorage.setItem('simpleAuth', 'true');
}

const selectedImage = ref<number | null>(null);
const images = ref<Image[]>([]);

function updateSelectedImage(imageId: number | null) {
  console.log("Nouvelle image sélectionnée:", imageId);
  selectedImage.value = imageId;
}

function toggleDarkMode() {
  darkMode.value = !darkMode.value;
  localStorage.setItem('darkMode', darkMode.value.toString());
  updateTheme();
}

function updateTheme() {
  if (darkMode.value) {
    document.documentElement.classList.add('dark');
  } else {
    document.documentElement.classList.remove('dark');
  }
}
</script>

<style scoped>
.app-content {
  display: flex;
  flex-direction: column;
  height: 100vh;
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
  background: white;
  border-radius: 10px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
  width: 100%;
}

.right-section {
  flex: 1.20;
  min-width: 250px; /* Taille minimale pour éviter qu'elle soit trop petite */
  max-width: 450px; /* Empêche la section de déborder */
  width: 100%;
  height: 50%;
  padding: 40px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
}
</style>