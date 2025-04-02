<script setup lang="ts">
import { ref } from 'vue';
import { getSimilarImages } from '../http-api';

const props = defineProps<{ selectedImage: number | null }>();

const sameimagesbool = ref(false);
const numberOfImages = ref(5); // basevalue
const descriptor = ref('histogram_2D'); // basevalue

// type obliger pour avoir le bon type dans le reponse
const similarImages = ref<{ name: string; id: number; size: string; format: string; score: string }[]>([]);
const isLoading = ref(false);

function togglesameimages() {
  sameimagesbool.value = !sameimagesbool.value;
  similarImages.value = []; // clear la liste
}

async function fetchSimilarImages() {
  if (props.selectedImage === null) return;

  isLoading.value = true;
  try {
    // Assurer que les données récupérées correspondent bien au type attendu
    const images = await getSimilarImages(props.selectedImage, numberOfImages.value, descriptor.value);
    similarImages.value = images as { name: string; id: number; size: string; format: string; score: string }[]; // cast sinon sa pete
  } catch (error) {
    console.error('Erreur lors de la récupération des images similaires:', error);
  } finally {
    isLoading.value = false;
  }
}
</script>


<template>
  <div>
    <button @click="togglesameimages">Voir les images similairesss</button>

    <div v-if="sameimagesbool" class="metadata">
      <h3>Images Similaires</h3>

      <input v-model.number="numberOfImages" type="number" placeholder="Nombre d'images">

      <label for="descriptor">Descripteur :</label>
      <select v-model="descriptor">
        <option value="histogram_2d">Histogram 2D</option>
        <option value="histogram_3d">Histogram 3D</option>
      </select>

      <button @click="fetchSimilarImages">Envoyer</button>

      <h4>Résultats :</h4>
      <div v-if="isLoading">Chargement...</div>
      <ul v-else>
        <li v-for="image in similarImages" :key="image.id">
          <img :src="`/images/${image.id}`" :alt="image.name" width="100" >
          <p><strong>{{ image.name }}</strong> ({{ image.size }}, {{ image.format }})</p>
          <p>Score de similarité : <strong>{{ image.score }}</strong></p>
        </li>
      </ul>
    </div>
  </div>
</template>

