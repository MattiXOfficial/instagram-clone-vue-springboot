<script setup lang="ts">
//Fichier pour interagir avec les images -> select et delete
import { ref, onMounted } from 'vue';
import { getImages, getimgfordisplay, deleteImageFromServer, getMetadataForImage } from '../http-api';
import type { Image, Metadata } from '../http-api';

const images = ref<Image[]>([]); // Meme modif que ds imagegallertye
const selectedImage = ref<number | null>(null);
const displayedImageUrl = ref('');
const imageMetadata = ref<Metadata | null>(null); // Stocke les métadonnées de l'image

async function loadImages() {
  try {
    images.value = await getImages();
  } catch (error) {
    console.error('Erreur chargement img :', error);
  }
}

function selectFirstImage() {
  if (images.value.length > 0) {
    selectedImage.value = images.value[0].id;
    displaySelectedImage();
  }
}

function displaySelectedImage() {
  if (selectedImage.value !== null) {
    getimgfordisplay(selectedImage.value).then((blob) => { 
      const reader = new FileReader();
      reader.readAsDataURL(blob); //blob = response.data récupéré de httpapi
      reader.onload = function () {
        displayedImageUrl.value = reader.result as string;
      };
    });
  }
}

async function deleteSelectedImage() {
  if (selectedImage.value === null) return;

  try {
    await deleteImageFromServer(selectedImage.value);

    const imageIndex = images.value.findIndex(image => image.id === selectedImage.value);
    if (imageIndex !== -1) {
      images.value = images.value.filter(image => image.id !== selectedImage.value);
    }

    if (images.value.length > 0 && selectedImage.value !== null) {
      selectedImage.value = images.value[0].id;
      displaySelectedImage();
    } else {
      selectedImage.value = null;
      displayedImageUrl.value = '';
    }

    location.reload();
  } catch (error) {
    console.error('Erreur lors de la suppression de l\'image:', error);
  }
}

async function showImageMetadata() {
  if (selectedImage.value !== null) {
    toggleshowmeta();
    try {
      imageMetadata.value = await getMetadataForImage(selectedImage.value); // Appel à l'API pour récupérer les métadonnées
    } catch (error) {
      console.error('Erreur lors de la récupération des métadonnées:', error);
    }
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


onMounted(() => {
  loadImages().then(selectFirstImage);
});

const sameimagesbool = ref(false);
const showmetabool = ref(false);
function togglesameimages() {
  sameimagesbool.value = !sameimagesbool.value;
}
function toggleshowmeta(){
  showmetabool.value = !showmetabool.value;
}

const numberOfImages = ref(''); //a modif apres avec entrer de l'utilisateur
const descriptor = ref('');
function submitMetadata() {
  //pour traiter entrer useur
  console.log(`Nombre d'images : ${numberOfImages.value}`);
  console.log(`Déscripteur : ${descriptor.value}`);
}

</script>

<template>
  <div class="css">
    <select v-model="selectedImage" @change="displaySelectedImage" style="width: 200px;">
      <option v-for="image in images" :key="image.id" :value="image.id">{{ image.name }}</option>
    </select>
    <img v-if="displayedImageUrl" :src="displayedImageUrl" alt="Image sélectionnée" height="50%" width="50%">

    <button @click="deleteSelectedImage">Supprimer l'image</button>
    <button @click="downloadSelectedImage" v-if="displayedImageUrl">Télécharger l'image</button>
    <button @click="togglesameimages">Voir les images similaires</button>
    
    <div v-if="sameimagesbool" class="metadata">
      <h3>Images Similaires</h3>
  
      <input v-model="numberOfImages" type="number" placeholder="Nombre d'images">
      <input v-model="descriptor" type="text" placeholder="Déscripteur">

      <span class="percentage-text">Pourcentage de compatibilitée :</span>
      <span id="percentage-display" class="percentage-value"></span>
  
        <button @click="submitMetadata">Soumettre</button>
    </div>
    <button @click="showImageMetadata">Afficher les métadonnées</button>
    <div v-if="showmetabool">
      <h3> Histo 2d                    Histo 3d</h3>
    </div>

  </div>
</template>


<style scoped>
.css {
  background-color: aqua;
  /*mega css de fou*/
}
.metadata {
  margin-top: 20px;
}

input[type="number"] {
  width: 100%;
  padding: 5px;
}

label {
  display: block;
  margin-bottom: 5px;
}

input[type="text"], input[type="number"] {
  width: 100%;
  padding: 5px;
  margin-bottom: 10px;
}

.percentage-text {
  font-weight: bold;
  margin-right: 10px;
}

.percentage-value {
  font-size: 24px;
  color: #333;
}

</style>
