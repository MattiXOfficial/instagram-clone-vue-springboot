
<template>
    <div class="image-gallery">
      <h2>Images de la galerie</h2>
      <img v-for="image in images" :key="image.id" :src="`/images/` + image.id" :alt="image.name">
    </div>
  </template>
  
  <script setup lang="ts">
  import { ref, onMounted } from 'vue';
  import { getImages } from '../http-api';
  import type { Image } from '../http-api';
  
  const images = ref<Image[]>([]); //enelve soulignement rouge du type des image.id etc
  
  async function loadImages() {
    try {
      images.value = await getImages();
    } catch (error) {
      console.error('Erreur chargement img :', error);
    }
  }
  
  onMounted(() => {
    loadImages();
  });
  </script>
  