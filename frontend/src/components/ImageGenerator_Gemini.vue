<template>
  <div class="container">
    <h1>Générateur d'image IA (Gemini)</h1>

    <input v-model="prompt" placeholder="Décris une image..." class="prompt-input" />
    <button @click="generateImage" :disabled="loading">
      {{ loading ? "Chargement..." : "Générer" }}
    </button>

    <div v-if="text" class="description">{{ text }}</div>
    <img v-if="imageSrc" :src="imageSrc" class="generated-image" />

    <button v-if="imageSrc && !saving" @click="saveImage">Enregistrer l’image</button>
    <p v-if="saving">Enregistrement en cours...</p>
    <p v-if="successMessage">{{ successMessage }}</p>
  </div>
</template>

<script lang="ts" setup>
import { ref } from 'vue'

const prompt = ref('')
const imageSrc = ref('')
const text = ref('')
const loading = ref(false)
const saving = ref(false)
const successMessage = ref('')

const generateImage = async () => {
  loading.value = true
  imageSrc.value = ''
  text.value = ''
  successMessage.value = ''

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

const saveImage = async () => {
  saving.value = true
  successMessage.value = ''

  // 🔁 Convertir base64 en blob
  const blob = await (await fetch(imageSrc.value)).blob()
  const file = new File([blob], "generated-image-gemini.png", { type: blob.type })

  const formData = new FormData()
  formData.append('file', file)

  const response = await fetch('http://localhost:8181/images', {
    method: 'POST',
    body: formData
  })

  if (response.ok) {
    successMessage.value = '✅ Image enregistrée avec succès !'
  } else {
    successMessage.value = '❌ Échec de l’enregistrement.'
  }

  saving.value = false
}
</script>