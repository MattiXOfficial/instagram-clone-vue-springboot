<template>
  <div class="container">
    <h2>Générateur d'images</h2>
    <h4>Gemini 2.0 Flash Experimental</h4>

    <input v-model="prompt" placeholder="Décrivez une image..." class="prompt-input" />
    <button @click="generateImage" :disabled="loading" class="submit-button">
      {{ loading ? "Chargement..." : "Générer" }}
    </button>

    <div v-if="text" class="description">{{ text }}</div>
    <br />
    <img v-if="imageSrc" :src="imageSrc" class="generated-image" />

    <button v-if="imageSrc && !saving" @click="saveImage" class="save-button">Enregistrer l’image</button>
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

<style scoped>

.prompt-input {
  display: flex;
  gap: 10px;
  margin: 15px 0;
}

input {
  flex-grow: 1;
  padding: 10px 15px;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  background-color: var(--input-bg);
  color: var(--text-color);
}

.submit-button, .save-button {
  padding: 10px 15px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
  flex-grow: 1;
}

.submit-button, .save-button { 
 
  background-color: var(--primary-color);
  color: white;
}

.submit-button:hover {
  background-color: var(--primary-dark);
  transform: translateY(-2px);
}

.save-button:hover {
  background-color: var(--primary-dark);
  transform: translateY(-2px);
}

</style>