<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { getImages, getimgfordisplay, deleteImageFromServer, getMetadataForImage } from '../http-api';
import type { Image, Metadata } from '../http-api';
import ImageGallery from './ImageGallery.vue';

const emit = defineEmits(['update-selected-image']);

const images = ref<Image[]>([]);
const selectedImage = ref<number | null>(null);
const displayedImageUrl = ref('');
const imageMetadata = ref<Metadata | null>(null);
const showMetadata = ref(false); // Nouvelle ref pour le toggle

async function loadImages() {
  try {
    images.value = await getImages();
  } catch (error) {
    console.error('Erreur chargement img :', error);
  }
}

function selectImage(imageId: number) {
  selectedImage.value = imageId;
  emit('update-selected-image', imageId); 
  displaySelectedImage();
  showMetadata.value = false; // Reset le toggle quand on change d'image
}

function selectFirstImage() {
  if (images.value.length > 0) {
    selectImage(images.value[0].id);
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
      selectImage(images.value[0].id);
    } else {
      selectedImage.value = null;
      displayedImageUrl.value = '';
      emit('update-selected-image', null);
    }
  } catch (error) {
    console.error('Erreur lors de la suppression de l\'image:', error);
  }
}

async function toggleMetadata() {
  if (!showMetadata.value && selectedImage.value !== null) {
    try {
      imageMetadata.value = await getMetadataForImage(selectedImage.value);
      showMetadata.value = true;
    } catch (error) {
      console.error('Erreur lors de la récupération des métadonnées:', error);
    }
  } else {
    showMetadata.value = !showMetadata.value;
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
  <div class="select-and-delete-container">
    <select v-model="selectedImage" @change="selectImage(selectedImage!)" class="image-selector">
      <option v-for="image in images" :key="image.id" :value="image.id">{{ image.name }}</option>
    </select>
    <div class="action-buttons">
      <button @click="deleteSelectedImage" class="action-button delete-button">Supprimer</button>
      <button @click="downloadSelectedImage" v-if="displayedImageUrl" class="action-button download-button">Télécharger</button>
      <button 
        @click="toggleMetadata" 
        class="action-button metadata-button"
        :class="{ 'active': showMetadata }"
      >
        {{ showMetadata ? 'Masquer les Métadonnées' : 'Voir les Métadonnées' }}
      </button>
    </div>
    <div class="main-image-container">
      <img v-if="displayedImageUrl" :src="displayedImageUrl" class="main-image">
    </div>
    <div v-if="showMetadata && imageMetadata" class="metadata-display">
      <h3>Informations de l'image :</h3>
      <p><strong>Nom :</strong> {{ imageMetadata.file }}</p>
      <p><strong>Taille :</strong> {{ imageMetadata.size }}</p>
      <p><strong>Format :</strong> {{ imageMetadata.format }}</p>
      <p><strong>Id :</strong> {{ imageMetadata.id }}</p>
    </div>
    <ImageGallery 
      :images="images" 
      @image-selected="selectImage" 
      :selectedImageId="selectedImage"
    />
  </div>
</template>
