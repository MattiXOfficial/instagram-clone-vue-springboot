# Project L2A - Dev logiciel

## Description
Ce projet consiste à développer une application de recherche d’image par similarité avec une architecture client-serveur. Le serveur repose sur Java et PostgreSQL pour l’indexation des images, tandis que le client utilise Vue.js et TypeScript.

## Environnement de Développement

### Serveur
Le serveur est développé en **Java (JDK 17)** avec les bibliothèques suivantes :
- **Spring Boot** : 3.4.1  
- **BoofCV** : 1.1.2  
- **PostgreSQL JDBC Driver** : 42.7.1  
- **pgvector** : 0.1.4  

Il utilise **PostgreSQL** avec l’extension **pgvector** pour l’indexation des images.

Le serveur a été testé sur les environnements suivants :  
✅ **Debian 12** (Bookworm)  
 

### Client
Le client est développé en **TypeScript** avec **Vue.js (3.x)**.

Le client a été testé sur les navigateurs suivants :  
✅ **Brave**  
✅ **Google Chrome**  
✅ **Firefox**  

## Installation

### Prérequis
🔹 **Serveur** :
- Java **JDK 17**  
- PostgreSQL avec l’extension **pgvector**   
- Maven ou Gradle pour la gestion des dépendances 

🔹 **Client** :
- Node.js (version recommandée : 18.x)  
- npm 

### Instructions de déploiement

#### Installation client/serveur
```bash
# Cloner le dépôt
git clone https://gitlab.emi.u-bordeaux.fr/pdl-l3/teams/2025/l2/l2a.git
cd l2a

# Installer les dépendances (si Maven est utilisé)
mvn clean install  

# Lancer le serveur
mvn --projects backend spring-boot:run 
```
⚠️ Assurez-vous que PostgreSQL est bien installé et que la base de données est configurée avec l’extension **pgvector**.

L'application est accessible via **http://localhost:8181** par défaut.

## Cahier des besoins
✅ Besoin 1, 2, 3, 5, 6, 7, 8, 10, 12, 13, 14, 15, 16, 17, 18  
⚠️ **Besoin 4 :**   
    partie frontend fonctionnel
    mais la partie backend pour trouver les images similaires ne fonctionne pas. Mais les histogrammes sont genérés et stockés dans la BDD pour chaque images.  
⚠️ **Besoin 9:**  
    la partie frontend est implémeté
    mais la partie backend n'est pas operationnel, nous n'avons pas encore eu le temps d'implanté la partie pour accepter les paramètres dans l'url de type **/similar?number=N&descriptor=DESCR**   
⚠️ **Besoin 11:**  
    Non implémenté
    les images ne sont pas cliquables mais les métadonnées sont accessibles via **.../images**  
<details>
  <summary>test</summary>

  ## Partie cachée

  Cette section contient des informations supplémentaires qui ne sont visibles que lorsque l'utilisateur clique sur le résumé ci-dessus.

  - Point 1
  - Point 2
  - Point 3

</details>

## Tests & Compatibilité

| **Composant** | **Systèmes d’exploitation testés** | **Navigateurs testés** |
|--------------|---------------------------------|----------------------|
| **Serveur** | Debian 12 Bookworm | N/A |
| **Client** | Linux, Windows | Brave, Google Chrome, Firefox |

## Contribution
💡 Si vous souhaitez contribuer :  
1. Forkez le projet  
2. Ouvrez une **pull request** 🚀  

## Licence
📜 Ce projet est sous licence **MIT**.
