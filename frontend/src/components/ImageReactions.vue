<script setup lang="ts">
import { ref, watch, onMounted } from 'vue';
import { getImageReacts } from '../http-api'; // Import de la requête

interface Reacts {
  likes: number;
  comments: string[];
}

const props = defineProps<{ selectedImageId: number | null }>();
const imageReacts = ref<Reacts | null>(null);

async function fetchReacts(imageId: number) {
  try {
    imageReacts.value = await getImageReacts(imageId);
  } catch (error) {
    console.error("Erreur lors de la récupération des statistiques :", error);
  }
}

// Mettre à jour les Reacts lorsque l'image change
watch(() => props.selectedImageId, (newId) => {
  if (newId !== null) {
    fetchReacts(newId);
  }
});

onMounted(() => {
  if (props.selectedImageId !== null) {
    fetchReacts(props.selectedImageId);
  }
});
</script>


<template>
  <div v-if="imageReacts" class="image-Reactsions">
    <p>👍 Likes : {{ imageReacts.likes }}</p>
    <div v-if="imageReacts.comments.length">
      <h4>💬 Commentaires :</h4>
      <ul>
        <li v-for="(comment, index) in imageReacts.comments" :key="index">
          {{ comment }}
        </li>
      </ul>
    </div>
    <p v-else>Aucun commentaire pour cette image.</p>
  </div>
</template>

<style scoped>
.image-Reactsions {
  margin-top: 10px;
  padding: 10px;
  background: #f1f1f1;
  border-radius: 5px;
  text-align: center;
  font-weight: bold;
}

ul {
  list-style: none;
  padding: 0;
}

li {
  background: white;
  padding: 5px;
  margin: 5px 0;
  border-radius: 4px;
}
</style>
