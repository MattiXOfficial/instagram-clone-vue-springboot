<template>
    <div class=container>
      <h2>Générateur d’images</h2>
      <h4> OpenAI Dall-E 2</h4>
      <input v-model="prompt" placeholder="Décrivez une image..." class="prompt-input" />
      <button @click="generate" :disabled="loading" class="submit-button">
      {{ loading ? "Chargement..." : "Générer" }}
    </button>
  
      <div v-if="imageUrl" class="mt-6">
        <h2 class="text-lg mb-2">Résultat :</h2>
        <img :src="imageUrl" alt="Image générée" class="max-w-md rounded shadow" />
      </div>
    </div>
  </template>
  
  <script lang="ts" setup>
  import { ref } from 'vue'
  
  const prompt = ref('')
  const imageUrl = ref('')
  const loading = ref(false)
  
  async function generate() {
    loading.value = true
  if (!prompt.value.trim()) {
    alert("Veuillez entrer une description");
    return;
  }
  
  try {
    const res = await fetch('http://localhost:8181/auth/generate-image-openai', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ prompt: prompt.value }),
    });
    
    if (!res.ok) throw new Error(await res.text());
    
    const data = await res.json();
    if (data.error) throw new Error(data.error);
    
    imageUrl.value = data.imageUrl;
  } catch (error) {
    console.error("Erreur:", error);
    alert("Échec de génération: " + error);
  }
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

.submit-button {
  padding: 10px 15px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
  flex-grow: 1;
}

.submit-button {
  background-color: var(--primary-color);
  color: white;
}

.submit-button:hover {
  background-color: var(--primary-dark);
  transform: translateY(-2px);
}

</style>
