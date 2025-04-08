<template>
  <div class="container">
    <h1>Générateur d'image IA (Gemini)</h1>

    <input v-model="prompt" placeholder="Décris une image..." class="prompt-input" />
    <button @click="generateImage" :disabled="loading">
      {{ loading ? "Chargement..." : "Générer" }}
    </button>

    <div v-if="text" class="description">{{ text }}</div>
    <img v-if="imageSrc" :src="imageSrc" class="generated-image" />
  </div>
</template>

<script lang="ts" setup>
import { ref } from 'vue'

const prompt = ref('')
const imageSrc = ref('')
const text = ref('')
const loading = ref(false)

const generateImage = async () => {
  loading.value = true
  imageSrc.value = ''
  text.value = ''

  const response = await fetch('http://localhost:8181/auth/generate-image-gemini', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ prompt: prompt.value })
  })

  const data = await response.json()
  loading.value = false

  if (data.image) imageSrc.value = `data:image/png;base64,${data.image}`
  if (data.text) text.value = data.text
}
</script>

<style scoped>
.container {
  max-width: 600px;
  margin: auto;
  text-align: center;
}
.prompt-input {
  width: 80%;
  padding: 10px;
  font-size: 1rem;
}
button {
  margin-top: 10px;
  padding: 10px 20px;
}
.generated-image {
  margin-top: 20px;
  max-width: 100%;
}
.description {
  margin-top: 10px;
  font-style: italic;
}
</style>