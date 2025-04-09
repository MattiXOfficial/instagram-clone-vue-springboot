<template>
    <div class=container>
      <h2>Générateur d’images</h2>
      <h4> OpenAI Dall-E 2</h4>
      <input v-model="prompt" placeholder="Décris une image..." class="prompt-input" />
      <button @click="generate" :disabled="loading">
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
