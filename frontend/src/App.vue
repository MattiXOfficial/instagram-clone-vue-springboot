<template>
    <div id="app">
      <!-- Navbar affichée seulement si l'utilisateur est connecté -->
      <nav v-if="currentUser" class="navbar navbar-expand navbar-dark bg-dark">
        <a href="/" class="navbar-brand">bezKoder</a>
        <div class="navbar-nav mr-auto">
          <li class="nav-item">
            <router-link to="/home" class="nav-link">
              <font-awesome-icon icon="home" /> Home
            </router-link>
          </li>
          <li v-if="showAdminBoard" class="nav-item">
            <router-link to="/admin" class="nav-link">Admin Board</router-link>
          </li>
          <li v-if="showModeratorBoard" class="nav-item">
            <router-link to="/mod" class="nav-link">Moderator Board</router-link>
          </li>
          <li class="nav-item">
            <router-link to="/user" class="nav-link">User</router-link>
          </li>
        </div>
  
        <div class="navbar-nav ml-auto">
          <li class="nav-item">
            <router-link to="/profile" class="nav-link">
              <font-awesome-icon icon="user" />
              {{ currentUser.username }}
            </router-link>
          </li>
          <li class="nav-item">
            <a class="nav-link" @click.prevent="logOut">
              <font-awesome-icon icon="sign-out-alt" /> LogOut
            </a>
          </li>
        </div>
      </nav>
  
      <!-- Affichage conditionnel -->
      <div class="container">
        <template v-if="currentUser">
          <!-- Afficher ces composants une fois l'utilisateur connecté -->
          <SelectAndDelete @update-selected-image="updateSelectedImage" />
          <UploadFile />
          <ImageReactions :images="images" :selectedImageId="selectedImage" />
          
          <!-- Router View pour d'autres pages -->
          <router-view />
        </template>
  
        <!-- Si pas connecté, afficher directement le Login/Register -->
        <div v-else class="auth-container">
          <Login v-if="!showRegister" />
          <Register v-else />
  
          <!-- Lien pour basculer entre Login et Register -->
          <p class="switch-form">
            <span v-if="!showRegister">
              Vous n'avez pas de compte ?
              <a href="#" @click.prevent="showRegister = true">Créez-en un</a>
            </span>
            <span v-else>
              Vous avez déjà un compte ?
              <a href="#" @click.prevent="showRegister = false">Connectez-vous</a>
            </span>
          </p>
        </div>
      </div>
    </div>
  </template>
  
  <script>
  import Login from "@/components/Login.vue";
  import Register from "@/components/Register.vue";
  
  export default {
    components: {
      Login,
      Register,
    },
    data() {
      return {
        showRegister: false, // Permet de basculer entre Login et Register
      };
    },
    computed: {
      currentUser() {
        return this.$store.state.auth.user;
      },
      showAdminBoard() {
        return this.currentUser?.roles?.includes("ROLE_ADMIN") || false;
      },
      showModeratorBoard() {
        return this.currentUser?.roles?.includes("ROLE_MODERATOR") || false;
      },
    },
    methods: {
      logOut() {
        this.$store.dispatch("auth/logout");
        this.$router.push("/login");
      },
    },
  };
  </script>
  
  <style scoped>
  .auth-container {
    max-width: 400px;
    margin: 50px auto;
    text-align: center;
  }
  
  .switch-form {
    margin-top: 15px;
  }
  
  .switch-form a {
    color: #007bff;
    text-decoration: none;
    font-weight: bold;
    cursor: pointer;
  }
  
  .switch-form a:hover {
    text-decoration: underline;
  }
  </style>  