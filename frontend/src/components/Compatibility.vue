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
  <div class="similar-images-container">
    <button @click="toggleSimilarImages" class="toggle-button">
      {{ showSimilarImages ? 'Masquer les images similaires' : 'Voir les images similaires' }}
    </button>

    <div v-if="showSimilarImages" class="similar-images-section">
      <div class="controls">
        <div class="control-group">
          <label for="numberOfImages">Nombre d'images :</label>
          <input 
            v-model.number="numberOfImages" 
            type="number" 
            id="numberOfImages" 
            min="1" 
            class="form-input"
            placeholder="Ex: 5">
        </div>
        
        <div class="control-group">
          <label for="descriptor">Descripteur :</label>
          <select 
            v-model="descriptor" 
            id="descriptor" 
            class="form-select">
            <option value="histogram_2d">Histogram 2D</option>
            <option value="histogram_3d">Histogram 3D</option>
          </select>
        </div>
      </div>

      <div v-if="isLoading" class="loading">Chargement...</div>
      
      <div v-else class="images-grid">
        <div v-for="image in similarImages" :key="image.id" class="image-card">
          <img :src="`/images/${image.id}`" :alt="image.name" class="similar-image">
          <div class="image-info">
            <p><strong>{{ image.name }}</strong></p>
            <p>{{ image.size }}, {{ image.format }}</p>
            <p>Score : <strong>{{ image.score }}</strong></p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style>
.similar-images-container {
  margin: 20px 0;
}

.toggle-button {
  background-color: #4CAF50;
  color: white;
  padding: 10px 15px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  margin-bottom: 15px;
}

.toggle-button:hover {
  background-color: #45a049;
}

.controls {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.control-group {
  display: flex;
  flex-direction: column;
  min-width: 200px;
}

.form-input, .form-select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.loading {
  padding: 20px;
  text-align: center;
  color: #666;
}

/* Nouveau style pour la grille à 4 colonnes */
.images-grid-container {
  width: 100%;
  overflow-x: auto;
  padding-bottom: 10px;
}

.images-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(200px, 1fr));
  gap: 20px;
  width: max-content;
  min-width: 100%;
}

.image-card {
  width: 200px;
  border: 1px solid #eee;
  border-radius: 8px;
  overflow: hidden;
  transition: transform 0.2s;
}

.image-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0,0,0,0.1);
}

.similar-image {
  width: 100%;
  height: 150px;
  object-fit: cover;
}

.image-info {
  padding: 10px;
  font-size: 13px;
}

/* Dark mode */
.dark .image-card {
  border-color: #444;
  background: #2a2a2a;
}

.dark .form-input, 
.dark .form-select {
  background: #333;
  color: #fff;
  border-color: #555;
}

/* Responsive */
@media (max-width: 900px) {
  .images-grid {
    grid-template-columns: repeat(4, 180px);
  }
  .image-card {
    width: 180px;
  }
}

@media (max-width: 768px) {
  .images-grid {
    grid-template-columns: repeat(4, 150px);
  }
  .image-card {
    width: 150px;
  }
}

@media (max-width: 600px) {
  .controls {
    flex-direction: column;
    gap: 10px;
  }
  
  .images-grid {
    grid-template-columns: repeat(2, 1fr); /* 2 colonnes sur mobile */
    width: 100%;
  }
  
  .image-card {
    width: 100%;
  }
}

</style>