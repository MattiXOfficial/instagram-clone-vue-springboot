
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
  
  <style>
    
  .image-gallery {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
    gap: 20px;
    padding: 20px;
    background-color: rgb(255, 208, 0);
  }
  
  .image-gallery img {
    width: 100%;
    height: auto;
    border-radius: 5px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }
  </style>