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

const currentImageIndex = computed(() => 
  images.value.findIndex(img => img.id === selectedImage.value)
);

const hasNextImage = computed(() => 
  currentImageIndex.value < images.value.length - 1
);

const hasPrevImage = computed(() => 
  currentImageIndex.value > 0
);

// Ajoutez ces méthodes
function nextImage() {
  if (hasNextImage.value) {
    selectImage(images.value[currentImageIndex.value + 1].id);
  }
}

function prevImage() {
  if (hasPrevImage.value) {
    selectImage(images.value[currentImageIndex.value - 1].id);
  }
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
    <div class="image-navigation-container">
      <button 
        @click="prevImage" 
        class="nav-arrow"
        :disabled="!hasPrevImage"
      >
        &larr;
      </button>
      
      <div class="main-image-container">
        <transition name="fade" mode="out-in">
          <img 
            v-if="displayedImageUrl" 
            :src="displayedImageUrl"
            class="main-image"
          >
        </transition>
      </div>
      
      <button 
        @click="nextImage" 
        class="nav-arrow"
        :disabled="!hasNextImage"
      >
        &rarr;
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
.image-navigation-container {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15px; /* Espace entre les flèches et l'image */
  margin: 20px 0;
}

.main-image-container {
  flex-grow: 1;
  max-width: calc(100% - 100px); /* Réserve de l'espace pour les flèches */
  display: flex;
  justify-content: center;
}

.nav-arrow {
  background: var(--primary-color);
  color: white;
  border: none;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  font-size: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transform: translateY(+20%);
}

.nav-arrow:hover:not(:disabled) {
  background: var(--primary-dark);
  transform: scale(1.1);
}

.nav-arrow:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: var(--background-dark);
}

.main-image {
  max-width: 100%;
  max-height: 60vh;
  object-fit: contain;
  border-radius: 8px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
}

/* Transition */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .image-navigation-container {
    gap: 8px;
  }
  .nav-arrow {
    width: 30px;
    height: 30px;
    font-size: 16px;
  }
}
</style>