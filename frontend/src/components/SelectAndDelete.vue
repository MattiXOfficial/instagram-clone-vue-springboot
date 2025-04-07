<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { getImages, getimgfordisplay, deleteImageFromServer, getMetadataForImage } from '../http-api';
import type { Image, Metadata } from '../http-api';
import ImageGallery from './ImageGallery.vue';

const emit = defineEmits(['update-selected-image']);

const images = ref<Image[]>([]);
const selectedImage = ref<number | null>(null);
const displayedImageUrl = ref('');
const imageMetadata = ref<Metadata | null>(null);
const showMetadata = ref(false);

const currentIndex = computed(() => {
  if (selectedImage.value === null) return -1;
  return images.value.findIndex(image => image.id === selectedImage.value);
});

const nextImage = computed(() => {
  if (images.value.length > 0 && currentIndex.value !== -1 && currentIndex.value < images.value.length - 1) {
    return images.value[currentIndex.value + 1];
  }
  return null;
});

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
  showMetadata.value = false;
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
  <div class="image-preview-container">
    <div
      v-if="images.length > 0 && currentIndex > 0"
      class="side-image left"
      @click="selectImage(images[currentIndex - 1].id)"
    >
      <img :src="`/images/${images[currentIndex - 1].id}`" :alt="images[currentIndex - 1].name" />
    </div>
    <div class="main-preview">
      <img v-if="displayedImageUrl" :src="displayedImageUrl" class="main-image-preview">
    </div>
    <div
      v-if="nextImage"
      class="side-image right"
      @click="selectImage(nextImage.id)"
    >
      <img :src="`/images/${nextImage.id}`" :alt="nextImage.name" />
    </div>
  </div>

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
.image-preview-container {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: var(--background-light);
  border-radius: 10px;
  margin-bottom: 15px;
}

.side-image {
  width: 100px;
  height: 70px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  opacity: 0.7;
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.side-image:hover {
  opacity: 1;
  transform: scale(1.05);
}

.side-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}


.main-preview {
  flex-grow: 1;
  display: flex;
  justify-content: center;
  align-items: center;
}

.main-image-preview {
  max-width: 90%;
  max-height: 400px; /* Ajustez la hauteur maximale selon vos besoins */
  border-radius: 10px;
  object-fit: contain;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.select-and-delete-container {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 10px;
  border-radius: 10px;
  background: var(--background-light);
  box-shadow: 0px 4px 6px rgba(0, 0, 0, 0.1);
  margin-bottom: 15px; /* Ajout de marge pour séparer de la galerie */
}

.dark .select-and-delete-container {
  background: var(--background-dark);
  box-shadow: none;
}

.image-selector {
  padding: 8px;
  border-radius: 5px;
}

.action-buttons {
  display: flex;
  justify-content: space-between;
}

.action-button {
  padding: 8px 12px;
  border-radius: 5px;
  cursor: pointer;
  background-color: var(--primary-color);
  color: white;
  border: none;
}

.delete-button {
  background-color: #e74c3c;
}

.metadata-button.active {
  background-color: var(--secondary-color);
}

.metadata-display {
  background: var(--background-light);
  padding: 10px;
  border-radius: 8px;
  box-shadow: 0px 2px 5px rgba(0, 0, 0, 0.1);
}

.dark .metadata-display {
  background: var(--background-dark);
  box-shadow: none;
}

.gallery-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr)); /* Ajustez la largeur minimale des colonnes selon vos besoins */
  gap: 8px;
  padding: 10px;
  background: var(--background-light);
  border-radius: 10px;
}

.gallery-grid img {
  width: 100%;
  height: 70px; /* Ajustez la hauteur des vignettes de la galerie */
  object-fit: cover;
  border-radius: 6px;
  cursor: pointer;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.gallery-grid img:hover {
  transform: scale(1.05);
  box-shadow: 0 3px 6px rgba(0, 0, 0, 0.2);
}

.gallery-grid img.selected-image {
  border: 2px solid var(--primary-color);
}
</style>