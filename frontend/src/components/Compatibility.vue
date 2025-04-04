<script setup lang="ts">
import { ref, watch } from 'vue';
import { getSimilarImages } from '../http-api';

const props = defineProps<{ selectedImage: number | null }>();

const showSimilarImages = ref(false);
const numberOfImages = ref(5);
const descriptor = ref('histogram_2d');
const similarImages = ref<{ name: string; id: number; size: string; format: string; score: string }[]>([]);
const isLoading = ref(false);

function toggleSimilarImages() {
  showSimilarImages.value = !showSimilarImages.value;
  if (!showSimilarImages.value) {
    similarImages.value = []; // Clear quand on masque
  } else if (props.selectedImage) {
    fetchSimilarImages(); // Charge quand on affiche
  }
}

async function fetchSimilarImages() {
  if (props.selectedImage === null) return;

  isLoading.value = true;
  try {
    const images = await getSimilarImages(props.selectedImage, numberOfImages.value, descriptor.value);
    similarImages.value = images as { name: string; id: number; size: string; format: string; score: string }[];
  } catch (error) {
    console.error('Erreur lors de la récupération des images similaires:', error);
  } finally {
    isLoading.value = false;
  }
}

watch([numberOfImages, descriptor], () => {
  if (showSimilarImages.value && props.selectedImage) {
    fetchSimilarImages();
  }
});

watch(() => props.selectedImage, () => {
  if (showSimilarImages.value) {
    fetchSimilarImages();
  }
});
</script>

<template>
  <div>
    <button 
      @click="toggleSimilarImages" 
      class="toggle-button"
    >
      {{ showSimilarImages ? 'Masquer les images similaires' : 'Voir les images similaires' }}
    </button>

    <div v-if="showSimilarImages" class="similar-images-section">
      <input v-model.number="numberOfImages" type="number" placeholder="Nombre d'images">
      
      <label for="descriptor">Descripteur :</label>
      <select v-model="descriptor" id="descriptor">
        <option value="histogram_2d">Histogram 2D</option>
        <option value="histogram_3d">Histogram 3D</option>
      </select>

      <div v-if="isLoading">Chargement...</div>
      <ul v-else>
        <li v-for="image in similarImages" :key="image.id">
          <img :src="`/images/${image.id}`" :alt="image.name">
          <p><strong>{{ image.name }}</strong> ({{ image.size }}, {{ image.format }})</p>
          <p>Score de similarité : <strong>{{ image.score }}</strong></p>
        </li>
      </ul>
    </div>
  </div>
</template>

<style>
.similar-images-section {
  margin-top: 20px;
  display: flex;
  flex-wrap: nowrap;  /* Pas de retour à la ligne, tout sur une ligne */
  overflow-x: auto;  /* Permet le défilement horizontal */
  gap: 10px;
  padding: 10px 0;
}

.similar-images-section li {
  list-style: none;
  display: inline-block;
  text-align: center;
}

.similar-images-section img {
  width: 100px;  /* Largeur des images similaires */
  height: 100px;  /* Hauteur des images similaires */
  object-fit: cover;
  border-radius: 8px;
}

</style>