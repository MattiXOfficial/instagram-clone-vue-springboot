<template>
  <div class="reactions-container">
    <p><strong>Likes :</strong> {{ likesCount }}</p>
    <button @click="likeImage" class="like-button">👍</button>
    <button @click="dislikeImage" class="dislike-button">👎</button>
  </div>

  <div class="commentaire-container">
    <p><strong>Commentaires : </strong></p>
    <ul>
      <li v-for="comment in comments">{{ comment.author }} : {{ comment.text }}</li>
    </ul>

    <div class="comment-input">
      <input v-model="newComment" placeholder="Ajouter un commentaire..." @keydown.enter="submitComment" />
      <button @click="submitComment" class="submit-comment-button">Envoyer</button>
    </div>
    
    <button @click="removeAllCommentsFromImage" class="remove-comments-button">
      Supprimer tous les commentaires
    </button>
  </div>
</template>


<script setup lang="ts">
import { ref, watch } from 'vue';
import axios from 'axios';
import { getImageLikes, addLike, removeLike, getImageComment,removeAllComments} from '../http-api';
import type { Comment } from '../http-api';


const props = defineProps<{
  images: { id: number; name: string }[];
  selectedImageId?: number | null;
}>();

const likesCount = ref<number>(0);
const comments = ref<Comment[]>([]);

const newComment = ref<string>("");

// Charge les likes
async function loadLikes() {
  if (props.selectedImageId !== null && props.selectedImageId !== undefined) {
    try {
      likesCount.value = await getImageLikes(props.selectedImageId);
    } catch (error) {
      console.error("Erreur chargement des likes :", error);
    }
  }
}

// Charge les commentaires
async function loadComments() {
  if (props.selectedImageId !== null && props.selectedImageId !== undefined) {
    try {
      const response = await getImageComment(props.selectedImageId);
      

      if (Array.isArray(response)) {
        comments.value = response.map(comment => ({
          author: comment.author || "Inconnu",  // si pas d'auteur
          text: comment.text || "Pas de commentaires sur cette photo"  // si pas de commentaire
        }));
      } else {
        comments.value = [];
      }

    } catch (error) {
      console.error("Erreur chargement des commentaires :", error);
      comments.value = []; // pour eviter un crash
    }
  }
}

// commentaires en JSON
async function submitComment() {
  if (!newComment.value.trim() || props.selectedImageId === null || props.selectedImageId === undefined) {
    return;
  }

  // Récupération du nom d'utilisateur depuis le localStorage
  const author = localStorage.getItem('username');
  
  if (!author) {
    console.error("Auteur non trouvé dans le localStorage");
    return;
  }

  try {
    const response = await axios.post(
      `/images/${props.selectedImageId}/reactions_addcomment`, 
      { 
        comment: newComment.value,
        author: author // ajout de l'auteur dans le body de la requête
      },
      {
        headers: { 'Content-Type': 'application/json' }
      }
    );

    console.log("Réponse serveur :", response.data);
    newComment.value = "";
    await loadComments();  // recharge les commentaires
  } catch (error) {
    console.error("Erreur ajout de commentaire :", error);
  }
}

async function removeAllCommentsFromImage() {
  if (props.selectedImageId !== null && props.selectedImageId !== undefined) {
    try {
      const response = await removeAllComments(props.selectedImageId);  // Appel de la fonction dans http-api.ts
      console.log(response);  // Affiche la réponse serveur si besoin
      comments.value = [];  // Efface les commentaires côté frontend après suppression
    } catch (error) {
      console.error("Erreur suppression des commentaires :", error);
    }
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
.reactions-container {
  display: flex;
  gap: 10px;
  align-items: center;
  justify-content: center;
  margin-top: 15px;
  padding: 15px;
  border-radius: 8px;
  background-color: var(--card-bg);
  box-shadow: var(--shadow);
}

.commentaire-container {
  margin-top: 15px;
  padding: 15px;
  border-radius: 8px;
  background-color: var(--card-bg);
  box-shadow: var(--shadow);
}

.commentaire-container p,
.commentaire-container li {
  color: var(--text-color);
}

.comment-input {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.comment-input input {
  flex: 1;
  padding: 8px;
  border: 1px solid var(--border-color);
  border-radius: 5px;
  background-color: var(--card-bg);
  color: var(--text-color);
}

.submit-comment-button,
.remove-comments-button {
  padding: 8px 12px;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  transition: background-color 0.2s;
  color: white;
}

.submit-comment-button {
  background-color: var(--primary-color);
}

.submit-comment-button:hover {
  background-color: var(--primary-hover);
}

.remove-comments-button {
  background-color: var(--danger-color);
  margin-top: 10px;
}

.remove-comments-button:hover {
  background-color: var(--danger-hover);
}

.like-button,
.dislike-button {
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
  background-color: var(--success-color);
  color: white;
}

.like-button:hover {
  background-color: var(--success-hover);
}

.dislike-button {
  background-color: var(--danger-color);
  color: white;
}

.dislike-button:hover {
  background-color: var(--danger-hover);
}

ul {
  list-style: none;
  padding: 0;
  margin-top: 10px;
}

li {
  padding: 8px 0;
  border-bottom: 1px solid var(--border-color);
  color: var(--text-color);
}

li:last-child {
  border-bottom: none;
}
</style>