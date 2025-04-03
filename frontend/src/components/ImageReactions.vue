<template>
  <div class="reactions-container">
    <p><strong>Likes :</strong> {{ likesCount }}</p>
    <button @click="likeImage" class="like-button"> 👍 </button>
    <button @click="dislikeImage" class="dislike-button"> 👎 </button>
  </div>

  <div class="commentaire-container">
    <p><strong>Commentaires : </strong></p>
    <ul>
      <li v-for="comment in comments" :key="comment.id">{{ comment.author }} : {{ comment.text }}</li>
    </ul>

    <div class="comment-input">
      <input v-model="newComment" placeholder="Ajouter un commentaire..." />
      <button @click="submitComment" class="submit-comment-button">Envoyer</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import axios from 'axios';
import { getImageLikes, addLike, removeLike, getImageComment} from '../http-api';
import type { Comment } from '../http-api';


const props = defineProps<{
  images: { id: number; name: string }[];
  selectedImageId?: number | null;
}>();

const likesCount = ref<number>(0);
const comments = ref<Comment[]>([]);

const newComment = ref<string>("");

// Charger les likes
async function loadLikes() {
  if (props.selectedImageId !== null && props.selectedImageId !== undefined) {
    try {
      likesCount.value = await getImageLikes(props.selectedImageId);
    } catch (error) {
      console.error("Erreur chargement des likes :", error);
    }
  }
}

// Charger les commentaires
async function loadComments() {
  if (props.selectedImageId !== null && props.selectedImageId !== undefined) {
    try {
      const response = await getImageComment(props.selectedImageId);
      
      // Vérification et extraction correcte des commentaires
      if (Array.isArray(response)) {
        comments.value = response.map(comment => ({
          id: comment.id,
          author: comment.author || "Inconnu",  // Si `author` est manquant
          text: comment.text || ""  // Si `text` est manquant
        }));
      } else {
        comments.value = [];
      }

    } catch (error) {
      console.error("Erreur chargement des commentaires :", error);
      comments.value = []; // Assurer une valeur par défaut en cas d'erreur
    }
  }
}

// Ajouter un commentaire avec JSON
async function submitComment() {
  if (!newComment.value.trim() || props.selectedImageId === null || props.selectedImageId === undefined) {
    return;
  }

  try {
    const response = await axios.post(
      `/images/${props.selectedImageId}/reactions_addcomment`, 
      { comment: newComment.value },  // Envoi du commentaire dans le corps de la requête en tant qu'objet JSON
      {
        headers: { 'Content-Type': 'application/json' } // On utilise application/json au lieu de multipart/form-data
      }
    );

    console.log("Réponse serveur :", response.data); // Debug
    newComment.value = ""; // Réinitialiser le champ de commentaire
    await loadComments();  // Recharger les commentaires après l'ajout
  } catch (error) {
    console.error("Erreur ajout de commentaire :", error);
  }
}



// Ajouter et retirer un like
async function likeImage() {
  if (props.selectedImageId !== null && props.selectedImageId !== undefined) {
    try {
      await addLike(props.selectedImageId);
      await loadLikes();
    } catch (error) {
      console.error("Erreur ajout like :", error);
    }
  }
}

async function dislikeImage() {
  if (props.selectedImageId !== null && props.selectedImageId !== undefined) {
    try {
      await removeLike(props.selectedImageId);
      await loadLikes();
    } catch (error) {
      console.error("Erreur remove like :", error);
    }
  }
}

// Recharger les likes et commentaires à chaque changement d'image
watch(() => props.selectedImageId, () => {
  loadLikes();
  loadComments();
}, { immediate: true });
</script>














<style scoped>
.commentaire-container {
  margin-top: 15px;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 5px;
  background-color: #f9f9f9;
}

.comment-input {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.comment-input input {
  flex: 1;
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 5px;
}

.submit-comment-button {
  padding: 8px 12px;
  border: none;
  border-radius: 5px;
  background-color: #007bff;
  color: white;
  cursor: pointer;
  transition: background-color 0.2s;
}

.submit-comment-button:hover {
  background-color: #0056b3;
}

.reactions-container {
  margin-top: 10px;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 5px;
  background-color: #f9f9f9;
  text-align: center;
}

.like-button {
  margin-top: 10px;
  padding: 8px 12px;
  border: none;
  border-radius: 5px;
  background-color: #007bff;
  color: white;
  cursor: pointer;
  transition: background-color 0.2s;
}

.reactions-container {
  display: flex;
  gap: 10px;
  align-items: center;
  justify-content: center;
  margin-top: 15px;
}

.like-button, .dislike-button {
  padding: 8px 16px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 5px;
}

.like-button {
  background-color: #4CAF50;  /* Vert */
  color: white;
}

.like-button:hover {
  background-color: #388E3C;
}

.dislike-button {
  background-color: #F44336;  /* Rouge */
  color: white;
}

.dislike-button:hover {
  background-color: #D32F2F;
}

</style>
