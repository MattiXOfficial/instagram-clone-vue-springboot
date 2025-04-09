<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';


const username = ref('');
const password = ref('');
const isLogin = ref(true);
const message = ref('');

/*
* Crédits pour les particules du background :
* https://codepen.io/argyleink/pen/dPyqgoe
*/

// Configuration des particules
const particleState = ref({
  x: 0,
  y: 0,
  distance: 300,
  duration: 1000,
  rate: 30,
  size: 60,
  hue: 200,
});

// Calcul de la force du mot de passe
const passwordStrength = computed(() => {
  if (!password.value || isLogin.value) return 0;
  
  let strength = 0;
  
  // Longueur
  if (password.value.length > 8) strength += 1;
  if (password.value.length > 12) strength += 1;
  
  // Complexité
  if (/[A-Z]/.test(password.value)) strength += 1; //Majuscule
  if (/[0-9]/.test(password.value)) strength += 1;  //Chiffre
  if (/[^A-Za-z0-9]/.test(password.value)) strength += 1; //Caractères spéciaux
  
  return Math.min(strength, 5);
});

// Couleur en fonction de la force
const getStrengthColor = computed(() => {
  const strength = passwordStrength.value;
  if (strength <= 1) return '#ff4444';
  if (strength <= 3) return '#ffbb33';
  return '#00C851';
});

// Génération de nombres aléatoires
function getRandomIntBetween(min: number, max: number) {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}

// Création d'une particule
function createParticle(x: number, y: number) {
  const particle = document.createElement('div');
  const size = getRandomIntBetween(5, particleState.value.size);
  
  particle.style.left = `${x}px`;
  particle.style.top = `${y}px`;
  particle.style.width = `${size}px`;
  particle.style.height = `${size}px`;
  particle.style.backgroundColor = Math.random() > 0.5
    ? `oklch(90% 80% ${particleState.value.hue + 180})`
    : `oklch(90% 80% ${particleState.value.hue + 90})`;
  particle.style.position = 'absolute';
  particle.style.borderRadius = '50%';
  particle.style.pointerEvents = 'none';
  particle.style.zIndex = '-1';
  
  return particle;
}

// Animation des particules
function shootParticles(x: number, y: number) {
  const emitter = document.getElementById('particle-emitter');
  if (!emitter) return;

  for (let i = 0; i < particleState.value.rate; i++) {
    const particle = createParticle(x, y);
    emitter.appendChild(particle);

    const angle = Math.random() * Math.PI * 2;
    const distance = getRandomIntBetween(50, particleState.value.distance);
    const duration = getRandomIntBetween(particleState.value.duration, particleState.value.duration + 500);

    const animation = particle.animate([
      { 
        transform: `translate(0, 0) scale(1)`,
        opacity: 1 
      },
      { 
        transform: `translate(${Math.cos(angle) * distance}px, ${Math.sin(angle) * distance}px) scale(0)`,
        opacity: 0 
      }
    ], {
      duration,
      easing: 'cubic-bezier(0, 0.2, 0.8, 1)',
    });

    animation.onfinish = () => particle.remove();
  }

  particleState.value.hue = (particleState.value.hue + 80) % 360;
}

// Gestion du clic pour les particules
function handleBackgroundClick(e: MouseEvent) {
  const rect = (e.currentTarget as HTMLElement).getBoundingClientRect();
  const x = e.clientX - rect.left;
  const y = e.clientY - rect.top;
  
  particleState.value.x = x;
  particleState.value.y = y;
  
  shootParticles(x, y);
}

// Envoi du formulaire
async function submitAuth() {
  const endpoint = isLogin.value ? '/auth/login' : '/auth/register';
  
  try {
    const response = await fetch(`http://localhost:8181${endpoint}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      body: new URLSearchParams({
        username: username.value,
        password: password.value
      })
    });

    const data = await response.json();
    
    if (!response.ok) {
      throw new Error(data.error || data.message || "Erreur inconnue");
    }
    
    message.value = data.message;
    
    if (isLogin.value && response.ok) {
      localStorage.setItem('simpleAuth', data.authToken || 'true');
      localStorage.setItem('username', username.value);
      window.location.href = '/';
    }
  } catch (error) {
    if (error instanceof SyntaxError) {
      message.value = "Erreur de format - le serveur a répondu avec du texte brut";
    } else if (error instanceof Error) {
      message.value = error.message;
    } else {
      message.value = "Erreur inconnue";
    }
  }
}

// Initialisation du système de particules
onMounted(() => {
  const emitter = document.createElement('div');
  emitter.id = 'particle-emitter';
  emitter.style.position = 'fixed';
  emitter.style.top = '0';
  emitter.style.left = '0';
  emitter.style.width = '100%';
  emitter.style.height = '100%';
  emitter.style.pointerEvents = 'none';
  emitter.style.zIndex = '0';
  emitter.style.overflow = 'hidden';
  document.body.appendChild(emitter);
});
</script>

<template>
  <div class="auth-container" @click="handleBackgroundClick">
    <div class="auth-card">
      <h1 class="auth-title">{{ isLogin ? 'Connexion' : 'Inscription' }}</h1>
      
      <form @submit.prevent="submitAuth" class="auth-form">
        <div class="input-group">
          <input 
            v-model="username" 
            placeholder=" " 
            required
            class="auth-input"
          >
          <label class="input-label">Nom d'utilisateur</label>
        </div>
        
        <div class="input-group">
          <input 
            v-model="password" 
            type="password" 
            placeholder=" " 
            required
            class="auth-input"
          >
          <label class="input-label">Mot de passe</label>
          
          <div v-if="!isLogin" class="password-help">
            <span class="help-icon">?</span>
            <div class="help-tooltip">
              <p>Votre mot de passe doit contenir :</p>
              <ul>
                <li>Minimum 8 caractères</li>
                <li>Au moins une majuscule</li>
                <li>Au moins un chiffre</li>
                <li>Un caractère spécial (optionnel)</li>
              </ul>
            </div>
          </div>
        </div>
        
        <div v-if="!isLogin" class="password-strength">
          <div class="strength-meter">
            <div 
              class="strength-bar" 
              :style="{
                width: `${(passwordStrength / 5) * 100}%`,
                backgroundColor: getStrengthColor
              }"
            ></div>
          </div>
          <div class="strength-feedback">
            <span v-if="password.length === 0">Force du mot de passe</span>
            <span v-else-if="passwordStrength <= 1" style="color: #ff4444">Faible</span>
            <span v-else-if="passwordStrength <= 3" style="color: #ffbb33">Moyen</span>
            <span v-else style="color: #00C851">Fort</span>
          </div>
        </div>
        
        <button type="submit" class="auth-button">
          {{ isLogin ? 'Se connecter' : "S'inscrire" }}
        </button>
      </form>
      
      <p class="auth-message" :class="{ error: message.includes('Erreur') }">
        {{ message }}
      </p>
      
      <button @click="isLogin = !isLogin" class="auth-toggle">
        {{ isLogin ? 'Créer un compte' : 'Déjà un compte ? Connectez-vous' }}
      </button>
    </div>
  </div>
</template>

<style scoped>
.auth-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
  position: relative;
  overflow: hidden;
  cursor: pointer;
}

.auth-card {
  width: 100%;
  max-width: 400px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  padding: 40px;
  transition: all 0.3s ease;
  position: relative;
  z-index: 1;
  pointer-events: auto;
}

.auth-title {
  text-align: center;
  margin-bottom: 30px;
  color: #2c3e50;
  font-size: 28px;
  font-weight: 600;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.input-group {
  position: relative;
}

.auth-input {
  width: 100%;
  padding: 15px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  transition: all 0.3s ease;
  background-color: #f9f9f9;
}

.auth-input:focus {
  outline: none;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(66, 153, 225, 0.2);
}

.auth-input:focus + .input-label,
.auth-input:not(:placeholder-shown) + .input-label {
  transform: translateY(-25px) scale(0.85);
  background: white;
  padding: 0 5px;
  left: 10px;
  color: var(--primary-color);
}

.input-label {
  position: absolute;
  left: 15px;
  top: 15px;
  color: #777;
  transition: all 0.3s ease;
  pointer-events: none;
}

.auth-button {
  background-color: var(--primary-color);
  color: white;
  border: none;
  padding: 15px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-top: 10px;
}

.auth-button:hover {
  background-color: var(--primary-dark);
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.auth-button:active {
  transform: translateY(0);
}

.auth-message {
  text-align: center;
  margin: 20px 0;
  color: #666;
  min-height: 24px;
}

.auth-message.error {
  color: #e74c3c;
}

.auth-toggle {
  background: none;
  border: none;
  color: var(--primary-color);
  cursor: pointer;
  font-size: 14px;
  text-align: center;
  width: 100%;
  padding: 10px;
  transition: all 0.3s ease;
}

.auth-toggle:hover {
  text-decoration: underline;
  color: var(--primary-dark);
}

/* Password Strength Meter */
.password-strength {
  margin-top: -15px;
  margin-bottom: 10px;
}

.strength-meter {
  height: 5px;
  background-color: #eee;
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 5px;
}

.strength-bar {
  height: 100%;
  transition: width 0.3s ease, background-color 0.3s ease;
}

.strength-feedback {
  font-size: 12px;
  color: #666;
  text-align: left;
}

/* Password Help Tooltip */
.password-help {
  position: absolute;
  right: 10px;
  top: 15px;
  cursor: help;
}

.help-icon {
  display: inline-block;
  width: 18px;
  height: 18px;
  line-height: 18px;
  text-align: center;
  border-radius: 50%;
  background-color: #ccc;
  color: white;
  font-size: 12px;
  font-weight: bold;
  transition: all 0.3s ease;
}

.password-help:hover .help-icon {
  background-color: var(--primary-color);
}

.help-tooltip {
  position: absolute;
  bottom: 100%;
  right: 0;
  width: 200px;
  padding: 10px;
  background: white;
  border-radius: 6px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
  font-size: 12px;
  line-height: 1.5;
  color: #333;
  opacity: 0;
  visibility: hidden;
  transform: translateY(10px);
  transition: all 0.3s ease;
  z-index: 10;
}

.password-help:hover .help-tooltip {
  opacity: 1;
  visibility: visible;
  transform: translateY(0);
}

.help-tooltip p {
  margin-bottom: 5px;
  font-weight: bold;
}

.help-tooltip ul {
  margin: 0;
  padding-left: 20px;
}

/* Dark mode */
.dark .auth-card {
  background: var(--background-secondary);
}

.dark .auth-container {
  background: linear-gradient(135deg, #3b3b3b 0%, #272727 100%);
} 

.dark .auth-title {
  color: var(--text-light);
}

.dark .auth-input {
  background: var(--input-bg);
  color: var(--text-light);
  border-color: var(--border-color);
}

.dark .input-label {
  color: var(--text-dark);
}

.dark .auth-input:focus + .input-label,
.dark .auth-input:not(:placeholder-shown) + .input-label {
  background: var(--background-secondary);
  color: var(--primary-color);
}

.dark .strength-meter {
  background-color: var(--border-color);
}

.dark .strength-feedback {
  color: var(--text-dark);
}

.dark .help-tooltip {
  background: var(--background-secondary);
  color: var(--text-light);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.4);
}

@media (max-width: 480px) {
  .auth-card {
    padding: 30px 20px;
  }
  
  .help-tooltip {
    width: 180px;
    right: -50px;
  }
}
</style>