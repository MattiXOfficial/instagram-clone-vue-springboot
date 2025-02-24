/// <reference types="vite/client" />
declare module '*.vue' { //sinon erreur avec l'import de Uploadfile.vue dans app.vue
    import type { DefineComponent } from 'vue';
    const component: DefineComponent<{}, {}, any>;
    export default component;
}