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
const showMetadata = ref(false); // Nouvelle ref pour le toggle metadata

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

//affiche l'image selectionne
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

//supprimer l'image selectionne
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

//affiche metadata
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
      <Compatibility :selectedImage="selectedImage" />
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
<style scoped>
/* Supprimez tous les styles en dur et remplacez-les par des variables */

.metadata-button.active {
  background-color: var(--info-hover);
  box-shadow: inset 0 0 5px rgba(0, 0, 0, 0.2);
}

.metadata-display {
  background-color: var(--card-bg);
  padding: 15px;
  border-radius: 8px;
  margin-top: 15px;
  color: var(--text-color);
  border: 1px solid var(--border-color);
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

.select-and-delete-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  background-color: var(--card-bg);
  border-radius: 8px;
  box-shadow: var(--shadow);
}

.image-selector {
  width: 200px;
  padding: 8px;
  border-radius: 4px;
  border: 1px solid var(--border-color);
  margin-bottom: 10px;
  background-color: var(--card-bg);
  color: var(--text-color);
}

.main-image-container {
  display: flex;
  justify-content: center;
  background-color: var(--bg-color);
  padding: 20px;
  border-radius: 8px;
}

.main-image {
  max-width: 100%;
  max-height: 500px;
  object-fit: contain;
  border-radius: 4px;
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
  color: white;
}

.delete-button {
  background-color: var(--danger-color, #dc3545);
}

.delete-button:hover {
  background-color: var(--danger-hover, #c82333);
}

.download-button {
  background-color: var(--success-color, #28a745);
}

.download-button:hover {
  background-color: var(--success-hover, #218838);
}

.metadata-button {
  background-color: var(--info-color, #17a2b8);
}

.metadata-button:hover {
  background-color: var(--info-hover, #138496);
}

.metadata-display {
  background-color: var(--card-bg);
  padding: 15px;
  border-radius: 8px;
  margin-top: 15px;
  color: var(--text-color);
}

/* Styles galerie */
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
  background-color: var(--card-bg);
}

.gallery-item:hover {
  transform: scale(1.03);
}

.gallery-item.selected {
  border-color: var(--primary-color);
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
  color: var(--text-color);
}
</style>