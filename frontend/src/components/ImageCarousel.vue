<script setup lang="ts">
import { ref } from 'vue';
import type { Props } from '../http-api';

// Définition des props que le composant reçoit du parent
const { images, selectedImageId } = defineProps<Props>();
// Définition de l'événement que le composant émet vers le parent lorsqu'une image est sélectionnée
const emit = defineEmits(['image-selected']);

// Fonction appelée lorsqu'une image du carrousel est cliquée
function handleImageClick(imageId: number) {
  // Émet l'événement 'image-selected' vers le composant parent avec l'ID de l'image cliquée
  emit('image-selected', imageId);
}

// Référence à l'élément HTML du conteneur du carrousel pour le manipulation du défilement
const carouselRef = ref<HTMLElement | null>(null);
// Variables pour la fonctionnalité de "drag to scroll" (glisser pour défiler)
let isDragging = false; // Indique si le dragging est en cours
let startX = 0; // Position X de la souris au début du drag
let scrollLeft = 0; // Position de défilement horizontal au début du drag

// Fonction appelée lorsque le bouton de la souris est enfoncé sur le carrousel
function startDrag(e: MouseEvent) {
  // Si la référence au conteneur du carrousel n'est pas encore disponible, on sort
  if (!carouselRef.value) return;
  isDragging = true; // Le dragging commence
  startX = e.pageX - carouselRef.value.offsetLeft; // Calcule la position X relative à l'élément
  scrollLeft = carouselRef.value.scrollLeft; // Enregistre la position de défilement actuelle
  carouselRef.value.style.cursor = 'grabbing'; // Change le curseur pour indiquer que l'on peut "attraper"
}

// Fonction appelée lorsque la souris bouge pendant que le bouton est enfoncé
function onDrag(e: MouseEvent) {
  // Si le dragging n'est pas en cours ou si la référence au conteneur n'est pas disponible, on sort
  if (!isDragging || !carouselRef.value) return;
  e.preventDefault(); // Empêche la sélection de texte pendant le drag
  const x = e.pageX - carouselRef.value.offsetLeft; // Nouvelle position X relative
  const walk = (x - startX) * 2; // Calcule la distance parcourue et la multiplie pour la vitesse du scroll
  carouselRef.value.scrollLeft = scrollLeft - walk; // Met à jour la position de défilement
}

// Fonction appelée lorsque le bouton de la souris est relâché ou que la souris quitte le carrousel
function stopDrag() {
  // Si la référence au conteneur n'est pas disponible, on sort
  if (!carouselRef.value) return;
  isDragging = false; // Le dragging s'arrête
  carouselRef.value.style.cursor = 'grab'; // Rétablit le curseur par défaut pour le "grab"
}
</script>

<template>
  <div
    ref="carouselRef"
    class="carousel-container"
    @mousedown="startDrag"
    @mousemove="onDrag"
    @mouseup="stopDrag"
    @mouseleave="stopDrag"
  >
    <div class="carousel-item-side left" @click="handleImageClick(images[0].id)">
      <img :src="`/images/${images[0].id}`" :alt="images[0].name" />
    </div>
    <div
      v-for="image in images"
      :key="image.id"
      class="carousel-item"
      :class="{ selected: image.id === selectedImageId }"
      @click="handleImageClick(image.id)"
    >
      <img :src="`/images/${image.id}`" :alt="image.name" />
    </div>
    <div class="carousel-item-side right" @click="handleImageClick(images[images.length - 1].id)">
      <img :src="`/images/${images[images.length - 1].id}`" :alt="images[images.length - 1].name" />
    </div>
  </div>
</template>

<style scoped>
.carousel-container {
  display: flex; /* Permet d'aligner les éléments en ligne */
  overflow-x: auto; /* Active le défilement horizontal si le contenu dépasse */
  gap: 12px; /* Espacement entre les éléments du carrousel */
  padding: 12px; /* Marge intérieure du conteneur */
  scroll-behavior: smooth; /* Ajoute une animation de défilement fluide */
  border-radius: 12px; /* Bords arrondis */
  background: var(--background-light); /* Couleur de fond (peut être une variable CSS) */
  cursor: grab; /* Curseur par défaut pour indiquer que l'on peut "attraper" et glisser */
  align-items: center; /* Alignement vertical des éléments au centre */
  user-select: none; /* Empêche la sélection de texte lors du glissement */
}

/* Masque la barre de défilement par défaut sur les navigateurs basés sur WebKit (Chrome, Safari) */
.carousel-container::-webkit-scrollbar {
  display: none;
}

.carousel-item {
  flex: 0 0 auto; /* Ne grandit ni ne rétrécit, taille automatique basée sur le contenu */
  width: 200px; /* Largeur fixe des éléments principaux du carrousel */
  height: 140px; /* Hauteur fixe des éléments principaux du carrousel */
  border-radius: 10px; /* Bords arrondis des éléments */
  overflow: hidden; /* Masque le contenu qui dépasse des bords */
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15); /* Ombre légère */
  transition: transform 0.2s ease, border 0.2s ease; /* Animation pour la transformation et la bordure */
  border: 2px solid transparent; /* Bordure transparente par défaut */
  cursor: pointer; /* Curseur de type pointeur au survol */
}

.carousel-item:hover {
  transform: scale(1.05); /* Légère augmentation de la taille au survol */
}

.carousel-item.selected {
  border-color: var(--primary-color); /* Couleur de la bordure pour l'image sélectionnée (peut être une variable CSS) */
  transform: scale(1.1); /* Augmentation de la taille de l'image sélectionnée */
}

.carousel-item img {
  width: 100%; /* L'image prend toute la largeur de son conteneur */
  height: 100%; /* L'image prend toute la hauteur de son conteneur */
  object-fit: cover; /* L'image est redimensionnée pour couvrir le conteneur sans déformation (peut être coupée) */
  pointer-events: none; /* Empêche l'image de déclencher des événements de souris (le conteneur .carousel-item gère les clics) */
}

/* Styles pour les images plus petites sur les côtés */
.carousel-item-side {
  width: 120px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
  cursor: pointer;
}

.carousel-item-side img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.carousel-item-side.left {
  transform: scale(0.8); /* Réduit la taille de l'image de gauche */
}

.carousel-item-side.right {
  transform: scale(0.8); /* Réduit la taille de l'image de droite */
}
</style>