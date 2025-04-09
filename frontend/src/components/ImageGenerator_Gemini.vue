<template>
  <div class="container">
    <h2>Générateur d'images</h2>
    <h4>Gemini 2.0 Flash Experimental</h4>

    <input v-model="prompt" placeholder="Décris une image..." class="prompt-input" />
    <button @click="generateImage" :disabled="loading">
      {{ loading ? "Chargement..." : "Générer" }}
    </button>

    <div v-if="text" class="description">{{ text }}</div>
    <img v-if="imageSrc" :src="imageSrc" class="generated-image" />

    <button v-if="imageSrc && !saving" @click="saveImage">Enregistrer l’image</button>
    <p v-if="saving">Enregistrement en cours...</p>
    <p v-if="successMessage">{{ successMessage }}</p>
    <p v-if="countdown > 0">🔄 Rechargement dans {{ countdown }} seconde<span v-if="countdown > 1">s</span>...</p>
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
const countdown = ref(0)

const generateImage = async () => {
  loading.value = true
  imageSrc.value = ''
  text.value = ''
  successMessage.value = ''
  countdown.value=0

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
  countdown.value =0

  const randomNumber = Math.floor(Math.random()*10000)

  // Convertir base64 en blob pour l'envoyer dans la BDD via addImage 
  // avec un numero aleatoire dans le nom du fichier pour eviter les conflits
  const blob = await (await fetch(imageSrc.value)).blob()
  const filename_generated = `generated-image-gemini-${randomNumber}.png`
  const file = new File([blob], filename_generated, { type: blob.type })

  const formData = new FormData()
  formData.append('file', file)

  const response = await fetch('http://localhost:8181/images', {
    method: 'POST',
    body: formData
  })

  if (response.ok) {
    successMessage.value = '✅ Image enregistrée avec succès !'
    countdown.value = 3

    const interval = setInterval(() => {
      countdown.value--
      if(countdown.value === 0){
        clearInterval(interval)
        location.reload()
      } 
    }, 1000 )
  } else {
    successMessage.value = '❌ Échec de l’enregistrement.'
  }

  saving.value = false
}
</script>