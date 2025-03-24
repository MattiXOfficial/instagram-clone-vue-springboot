<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { getImages, getimgfordisplay, deleteImageFromServer, getMetadataForImage } from '../http-api';
import type { Image, Metadata } from '../http-api';
import Compatibility from './Compatibility.vue';

const images = ref<Image[]>([]);
const selectedImage = ref<number | null>(null);
const displayedImageUrl = ref('');
const imageMetadata = ref<Metadata | null>(null);

async function loadImages() {
  try {
    images.value = await getImages();
  } catch (error) {
    console.error('Erreur chargement img :', error);
  }
}

function selectFirstImage() {
  if (images.value.length > 0) {
    selectedImage.value = images.value[0].id;
    displaySelectedImage();
  }
}

function displaySelectedImage() {
  if (selectedImage.value !== null) {
    getimgfordisplay(selectedImage.value).then((blob) => {
      const reader = new FileReader();
      reader.readAsDataURL(blob);
      reader.onload = function () {
        displayedImageUrl.value = reader.result as string;
      };
    });
  }
}

async function deleteSelectedImage() {
  if (selectedImage.value === null) return;

  try {
    await deleteImageFromServer(selectedImage.value);
    images.value = images.value.filter(image => image.id !== selectedImage.value);
    if (images.value.length > 0) {
      selectedImage.value = images.value[0].id;
      displaySelectedImage();
    } else {
      selectedImage.value = null;
      displayedImageUrl.value = '';
    }
    location.reload();
  } catch (error) {
    console.error('Erreur lors de la suppression de l\'image:', error);
  }
}

async function showImageMetadata() {
  if (selectedImage.value !== null) {
    try {
      imageMetadata.value = await getMetadataForImage(selectedImage.value);
    } catch (error) {
      console.error('Erreur lors de la récupération des métadonnées:', error);
    }
  }
}

function downloadSelectedImage() {
  if (!displayedImageUrl.value) return;
  const link = document.createElement('a');
  link.href = displayedImageUrl.value;
  link.download = images.value.find(img => img.id === selectedImage.value)?.name || 'image.jpg';
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
}

onMounted(() => {
  loadImages().then(selectFirstImage);
});
</script>

<template>
  <div class="css">
    <select v-model="selectedImage" @change="displaySelectedImage" style="width: 200px;">
      <option v-for="image in images" :key="image.id" :value="image.id">{{ image.name }}</option>
    </select>
    <img v-if="displayedImageUrl" :src="displayedImageUrl" alt="Image sélectionnée" height="50%" width="50%">

    <button @click="deleteSelectedImage">Supprimer l'image</button>
    <button @click="downloadSelectedImage" v-if="displayedImageUrl">Télécharger l'image</button>
    
    <button @click="showImageMetadata">Afficher les métadonnées</button>
    
    <div v-if="imageMetadata">
      <h3>Informations de l'image :</h3>
      <p><strong>Nom :</strong> {{ imageMetadata.file }}</p>
      <p><strong>Taille :</strong> {{ imageMetadata.size }}</p>
      <p><strong>Format :</strong> {{ imageMetadata.format }}</p>
      <p><strong>Id :</strong> {{ imageMetadata.id }}</p>
    </div>
    
    <Compatibility :selectedImage="selectedImage" />
  </div>
</template>

