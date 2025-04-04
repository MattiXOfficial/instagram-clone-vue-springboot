<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { getImages, getimgfordisplay, deleteImageFromServer, getMetadataForImage } from '../http-api';
import type { Image, Metadata } from '../http-api';
import Compatibility from './Compatibility.vue';
import ImageGallery from './ImageGallery.vue';

const emit = defineEmits(['update-selected-image']);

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

function selectImage(imageId: number) {
  selectedImage.value = imageId;
<<<<<<< HEAD
  emit('update-selected-image', imageId); 
=======
  emit('update-selected-image', imageId); //  Envoi de l'ID sélectionné à App.vue
>>>>>>> 3fd442cd0f45432e529d531165012da5b0bffcb6
  displaySelectedImage();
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
<<<<<<< HEAD
      emit('update-selected-image', null); 
=======
      emit('update-selected-image', null); // Remet à zéro l'ID dans App.vue
>>>>>>> 3fd442cd0f45432e529d531165012da5b0bffcb6
    }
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
  <div class="select-and-delete-container">
    <select v-model="selectedImage" @change="selectImage(selectedImage!)" class="image-selector">
      <option v-for="image in images" :key="image.id" :value="image.id">{{ image.name }}</option>
    </select>
    <div class="action-buttons">
      <button @click="deleteSelectedImage" class="action-button delete-button">Supprimer</button>
      <button @click="downloadSelectedImage" v-if="displayedImageUrl" class="action-button download-button">Télécharger</button>
      <button @click="showImageMetadata" class="action-button metadata-button">Métadonnées</button>
      <Compatibility :selectedImage="selectedImage" />
    </div>
    <div class="main-image-container">
      <img v-if="displayedImageUrl" :src="displayedImageUrl" class="main-image">
    </div>
    <div v-if="imageMetadata" class="metadata-display">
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
<style scoped>
.select-and-delete-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.image-selector {
  width: 200px;
  padding: 8px;
  border-radius: 4px;
  border: 1px solid #ccc;
  margin-bottom: 10px;
}

.main-image-container {
  display: flex;
  justify-content: center;
  background-color: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
}

.main-image {
  max-width: 100%;
  max-height: 500px;
  object-fit: contain;
  border-radius: 4px;
}
.compatibility-container {
  display: flex;
  justify-content: flex-start;
  width: 100%;
}

.action-buttons {
  display: flex;
  gap: 10px;
  justify-content: center;
  flex-wrap: wrap;
}

.action-button {
  padding: 10px 15px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.2s;
  font-size: 14px;
}

.delete-button {
  background-color: #dc3545;
  color: white;
}

.delete-button:hover {
  background-color: #c82333;
}

.download-button {
  background-color: #28a745;
  color: white;
}

.download-button:hover {
  background-color: #218838;
}

.metadata-button {
  background-color: #17a2b8;
  color: white;
}

.metadata-button:hover {
  background-color: #138496;
}

.metadata-display {
  background-color: #f8f9fa;
  padding: 15px;
  border-radius: 8px;
  margin-top: 15px;
}

/* style galerie*/
.image-gallery {
  margin-top: 30px;
}

.gallery-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 15px;
  margin-top: 15px;
}

.gallery-item {
  cursor: pointer;
  transition: transform 0.2s;
  border: 2px solid transparent;
  border-radius: 8px;
  padding: 5px;
}

.gallery-item:hover {
  transform: scale(1.03);
}

.gallery-item.selected {
  border-color: #007bff;
}

.thumbnail {
  width: 100%;
  height: 150px;
  object-fit: cover;
  border-radius: 6px;
}

.image-name {
  margin-top: 8px;
  text-align: center;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>