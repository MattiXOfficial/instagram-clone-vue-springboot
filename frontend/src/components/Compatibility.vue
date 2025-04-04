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
          <img :src="`/images/${image.id}`" :alt="image.name" width="100">
          <p><strong>{{ image.name }}</strong> ({{ image.size }}, {{ image.format }})</p>
          <p>Score de similarité : <strong>{{ image.score }}</strong></p>
        </li>
      </ul>
    </div>
  </div>
</template>

<style scoped>
.toggle-button {
  padding: 8px 16px;
  background-color: var(--primary-color);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.toggle-button:hover {
  background-color: var(--primary-hover);
}

.similar-images-section input[type="number"] {
  width: 60px;
  padding: 4px;
  text-align: center;
  border: 1px solid var(--border-color);
  border-radius: 4px;
}


.similar-images-section ul {
  list-style: none;
  padding: 0;
}

.similar-images-section li {
  margin: 10px 0;
  padding: 10px;
  background-color: var(--card-bg);
  border-radius: 4px;
}
</style>