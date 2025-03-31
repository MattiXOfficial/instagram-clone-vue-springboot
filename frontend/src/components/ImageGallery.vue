<script setup lang="ts">
import type { Image } from '../http-api';

interface Props {
  images: Image[];
  selectedImageId?: number | null;
}

// Déstructuration directe des props
const { images, selectedImageId } = defineProps<Props>();
const emit = defineEmits(['image-selected']);

function handleImageClick(imageId: number) {
  emit('image-selected', imageId);
}
</script>

<template>
    <div class="gallery-grid">
      <img 
        v-for="image in images" 
        :key="image.id" 
        :src="`/images/${image.id}`" 
        :alt="image.name"
        :class="{ 'selected-image': image.id === selectedImageId }"
        @click="handleImageClick(image.id)"
      />
    </div>
</template>