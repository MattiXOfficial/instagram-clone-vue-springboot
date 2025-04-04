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
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 10px;
  width: 100%;
}

.theme-toggle {
  background-color: var(--background-secondary);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  padding: 8px 12px;
  cursor: pointer;
  margin: 10px;
  font-size: 0.9em;
  transition: all 0.3s ease;
}

.theme-toggle:hover {
  transform: translateY(-1px);
}

.main-content {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.left-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 10px;
  gap: 20px;
}

.right-section {
  flex: 1;
  padding: 10px;
  overflow-y: auto;
}

.wide-select-delete {
  width: 100%;
}

.expanded-comments {
  height: 100%;
}
.theme-container {
  display: flex;
  align-items: center;
  gap: 10px;
}

.theme-indicator {
  font-size: 0.8em;
  color: var(--text-color);
  font-weight: 500;
}
</style>