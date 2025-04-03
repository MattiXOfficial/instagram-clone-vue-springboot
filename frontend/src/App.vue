<script setup lang="ts">
import SelectAndDelete from './components/SelectAndDelete.vue';
import UploadFile from './components/UploadFile.vue';
import ImageReactions from './components/ImageReactions.vue';
import { onMounted, ref } from 'vue';
import type { Image } from './http-api';
import LoginForm from './components/LoginForm.vue';
import LogoutButton from './components/LogoutButton.vue';

const isAuthenticated = ref(false);

// Vérification basique de l'authentification
onMounted(() => {
  // En production, utiliser un système de session/token
  isAuthenticated.value = localStorage.getItem('simpleAuth') === 'true';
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

</script>

<template>
  <LoginForm v-if="!isAuthenticated" @login-success="handleLoginSuccess" />
  <div v-else class="app-content">
  <LogoutButton/>
  <SelectAndDelete @update-selected-image="updateSelectedImage" />
  <UploadFile />
  <ImageReactions :images="images" :selectedImageId="selectedImage" />
</div>
</template>
<style>
body {
  font-family: 'Arial', sans-serif;
  background-color: #f4f4f4;
  margin: 0;
  padding: 0;
  color: #333;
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
  box-shadow: 0px 4px 10px rgba(0, 0, 0, 0.1);
}

.button-group {
  display: flex;
  gap: 10px;
  justify-content: center;
  flex-wrap: wrap;
}

button {
  background-color: #007bff;
  color: white;
  border: none;
  padding: 10px 15px;
  margin: 10px 5px;
  border-radius: 5px;
  cursor: pointer;
  transition: background 0.3s ease-in-out;
}

button:hover {
  background-color: #0056b3;
}

select {
  width: 200px;
  padding: 8px;
  border-radius: 4px;
  border: 1px solid #ccc;
  margin-bottom: 10px;
}

input[type="number"], input[type="file"] {
  padding: 10px;
  margin: 10px 0;
  border-radius: 5px;
  border: 1px solid #ccc;
  width: 100%;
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
  background-color: white;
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
  box-shadow: 0px 4px 8px rgba(0, 0, 0, 0.2);
}

.gallery-grid img.selected-image {
  border: 3px solid #007bff;
  box-sizing: border-box;
}

.metadata {
  background: white;
  padding: 20px;
  border-radius: 10px;
  box-shadow: 0px 4px 10px rgba(0, 0, 0, 0.1);
}

.container {
  padding: 20px;
  border-radius: 10px;
  box-shadow: 0px 4px 10px rgba(0, 0, 0, 0.1);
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
  background: white;
  border-radius: 5px;
  margin-bottom: 10px;
  box-shadow: 0px 2px 5px rgba(0, 0, 0, 0.1);
}

img {
  border-radius: 5px;
}
</style>