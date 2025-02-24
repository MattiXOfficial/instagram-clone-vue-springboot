<script setup lang="ts">
import SelectAndDelete from './components/SelectAndDelete.vue'
import ImageGallery from './components/ImageGallery.vue';
import UploadFile from './components/UploadFile.vue';

</script>

<template>
  <SelectAndDelete/>
  <ImageGallery /> <!-- affichage de la gallery d'img-->
  <UploadFile />
</template>

<style>
.body {
  background-color: black;
}
</style>
