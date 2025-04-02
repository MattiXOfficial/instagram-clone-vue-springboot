import { createStore } from "vuex";
import auth from "./modules/auth.module";

const store = createStore({
  modules: {
    auth, // Ajout du module d'authentification
  },
});

export default store;
