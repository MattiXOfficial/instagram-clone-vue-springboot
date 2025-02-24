


<script setup lang="ts">
//Fichier pour interagir avec les images -> select et delete
import { ref, onMounted } from 'vue';
import { getImages, getimgfordisplay,deleteImageFromServer } from '../http-api';
import type { Image } from '../http-api';


const images = ref<Image[]>([]); //meme modif que ds imagegallertye
const selectedImage = ref<number | null>(null);
const displayedImageUrl = ref('');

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
    getimgfordisplay(selectedImage.value).then((blob) => { //passage de la requete axios dans httpapi
      const reader = new FileReader();
      reader.readAsDataURL(blob); //blob = response.data recup de httpapi
      reader.onload = function () {
        displayedImageUrl.value = reader.result as string;
      };
    })
  }
}

async function deleteSelectedImage() {
  if (selectedImage.value === null) return;

  try {
    // demande a httpapi de delete 
    await deleteImageFromServer(selectedImage.value);

    // pour del l'img dla liste
    const imageIndex = images.value.findIndex(image => image.id === selectedImage.value);
    if (imageIndex !== -1) {
      // update tab img
      images.value = images.value.filter(image => image.id !== selectedImage.value);

    }

    // reset de la select car on delete l'img selection
    if (images.value.length > 0 && selectedImage.value !== null) {
      // on remet img [0] en selected
      selectedImage.value = images.value[0].id;
      displaySelectedImage(); // swap new image
    } else {
      // si plus d'img
      selectedImage.value = null;
      displayedImageUrl.value = '';
    }

    location.reload(); // reload la page quand bouton pressed et que delete est succes
  } catch (error) {
    console.error('Erreur lors de la suppression de l\'image:', error);
  }
}


onMounted(() => {
  loadImages().then(selectFirstImage);
});
</script>

<style scoped>
.css {
  background-color: aqua;
  /*mega css de fou*/
}
</style>


<template>
  <div class="css">
    <select v-model="selectedImage" @change="displaySelectedImage" style="width: 200px;">
      <option v-for="image in images" :key="image.id" :value="image.id">{{ image.name }}</option>
    </select>
    <img v-if="displayedImageUrl" :src="displayedImageUrl" alt="Image prise">

    <button @click="deleteSelectedImage">Supprimer l'image</button>
  </div>
</template>
