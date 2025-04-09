<template>
  <div class="reactions-container">
    <div class="like-section">
      <button 
        @click="incrementLike" 
        class="thumb-button up">
        👍
      </button>
      <span class="like-count">{{ likesCount }}</span>
      <button 
        @click="decrementLike" 
        class="thumb-button down">
        👎
      </button>
    </div>
  </div>

  <div class="commentaire-container">
    <p><strong>Commentaires</strong></p>
    <ul>
      <li v-for="comment in comments" class="comment-item">{{ comment.author }} : {{ comment.text }}</li>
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
import { getImageLikes, addLike, removeLike, getImageComment, removeAllComments } from '../http-api';
import type { Comment } from '../http-api';

const props = defineProps<{
  images: { id: number; name: string }[];
  selectedImageId?: number | null;
}>();

const likesCount = ref<number>(0);
const comments = ref<Comment[]>([]);
const newComment = ref<string>("");
const isLiked = ref<boolean>(false);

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

async function incrementLike() {
  if (props.selectedImageId === null || props.selectedImageId === undefined) return;
  
  try {
    await addLike(props.selectedImageId);
    await loadLikes();
  } catch (error) {
    console.error("Erreur like:", error);
  }
}

async function decrementLike() {
  if (props.selectedImageId === null || props.selectedImageId === undefined) return;
  
  try {
    await removeLike(props.selectedImageId);
    await loadLikes();
  } catch (error) {
    console.error("Erreur dislike:", error);
  }
}

// Charge les commentaires
async function loadComments() {
  if (props.selectedImageId !== null && props.selectedImageId !== undefined) {
    try {
      const response = await getImageComment(props.selectedImageId);
      
      if (Array.isArray(response)) {
        comments.value = response.map(comment => ({
          author: comment.author || "Inconnu",
          text: comment.text || "Pas de commentaires sur cette photo"
        }));
      } else {
        comments.value = [];
      }
    } catch (error) {
      console.error("Erreur chargement des commentaires :", error);
      comments.value = [];
    }
  }
}

async function submitComment() {
  if (!newComment.value.trim() || props.selectedImageId === null || props.selectedImageId === undefined) {
    return;
  }

  const author = localStorage.getItem('username');
  if (!author) {
    console.error("Auteur non trouvé dans le localStorage");
    return;
  }

  try {
    await axios.post(
      `/images/${props.selectedImageId}/reactions_addcomment`, 
      { 
        comment: newComment.value,
        author: author
      },
      {
        headers: { 'Content-Type': 'application/json' }
      }
    );
    newComment.value = "";
    await loadComments();
  } catch (error) {
    console.error("Erreur ajout de commentaire :", error);
  }
}

async function removeAllCommentsFromImage() {
  if (props.selectedImageId !== null && props.selectedImageId !== undefined) {
    try {
      await removeAllComments(props.selectedImageId);
      comments.value = [];
    } catch (error) {
      console.error("Erreur suppression des commentaires :", error);
    }
  }
}

watch(likesCount, (newVal, oldVal) => {
  if (newVal > oldVal) isLiked.value = true;
  if (newVal < oldVal) isLiked.value = false;
});

watch(() => props.selectedImageId, () => {
  loadLikes();
  loadComments();
}, { immediate: true });
</script>

<style scoped>
.reactions-container, .commentaire-container {
  background-color: var(--background-secondary);
  border-radius: 16px;
  padding: 10px;
  margin-bottom: 10px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
  border: 1px solid var(--border-color);
  width: 100%; /* ou une largeur fixe si nécessaire */
  max-width: 100%; /* Empêche le débordement */
  box-sizing: border-box; /* Inclut padding dans la largeur */
}

.like-section {
  display: flex;
  align-items: center;
  gap: 10px;
}

.thumb-button {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  padding: 0 10px;
  transition: all 0.3s ease;
  opacity: 0.7;
}

.thumb-button:hover {
  transform: scale(1.2);
  opacity: 1;
}

.thumb-button.active {
  opacity: 1;
  transform: scale(1.2);
}

.thumb-button.up.active {
  color: #4CAF50; /* Vert pour like */
}

.thumb-button.down.active {
  color: #f44336; /* Rouge pour dislike */
}

.like-section {
  display: flex;
  align-items: center;
  gap: 5px;
}

.like-count {
  font-size: 1.2rem;
  font-weight: bold;
  min-width: 30px;
  text-align: center;
}


.commentaire-container p {
  margin-top: 0;
  font-size: 1.1em;
}

.commentaire-container ul {
  list-style: none;
  padding: 0;
  margin: 15px 0;
  max-height: 200px;
  overflow-y: auto;
  width: 100%;
}

.comment-item {
  padding: 12px 15px;
  margin-bottom: 10px;
  background-color: var(--comment-bg);
  border-radius: 8px;
  border-left: 3px solid var(--primary-color);
  word-wrap: break-word;
  overflow-wrap: break-word;
  white-space: normal;
  max-width: 100%;
}

.comment-input {
  display: flex;
  gap: 10px;
  margin: 15px 0;
}

.comment-input input {
  flex-grow: 1;
  padding: 10px 15px;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  background-color: var(--input-bg);
  color: var(--text-color);
}

.submit-comment-button,
.remove-comments-button {
  padding: 10px 15px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
  flex-grow: 1;
}

.submit-comment-button {
  background-color: var(--primary-color);
  color: white;
}

.submit-comment-button:hover {
  background-color: var(--primary-dark);
  transform: translateY(-2px);
}

.remove-comments-button {
  background-color: var(--danger-color);
  color: white;
  width: 100%;
}

.remove-comments-button:hover {
  background-color: var(--danger-dark);
  transform: translateY(-2px);
}

@keyframes pulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.3); }
  100% { transform: scale(1); }
}

.heart-button.liked {
  animation: pulse 0.5s ease;
}
</style>