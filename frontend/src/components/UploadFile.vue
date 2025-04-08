<template>
  <div class="container">
    <div class="large-12 medium-12 small-12 cell">
      Mettre une image en ligne
      <label><span>Parcourir</span>
        <input type="file" id="file" ref="file" v-on:change="handleFileUpload($event)" />
      </label>
      <button v-on:click="submitFile()" class="submit_btn">Envoyer</button>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import { ref, onMounted } from 'vue';

export default {
  /*
    Defines the data used by the component
  */
  data() {
    return {
      file: ''
    };
  },

  methods: {
    /*
      Submits the file to the server
    */
    submitFile() {
      /*
        Initialize the form data
      */
      let formData = new FormData();

      /*
        Add the form data we need to submit
      */
      formData.append('file', this.file);

      /*
        Make the request to the POST /single-file URL
      */
      axios.post('/images', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
        .then(function () {
          console.log('SUCCESS!!');
          location.reload(true); // reload la page quand bouton pressed et que upload success
        })
        .catch((error) => {
          console.log('FAILURE!!');
          if (error.response && error.response.status === 415) {
            alert("Mauvais format d'image");

          }
          else{
              alert("Problem autre")
            }
        });
    },

    /*
      Handles a change on the file upload
    */
    handleFileUpload(event) {
      this.file = event.target.files[0];
    }
  }
};
</script>