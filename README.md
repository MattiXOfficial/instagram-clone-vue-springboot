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

🔹 **Client** :
- Node.js (version recommandée : 18.x)  
- npm 

### Instructions de déploiement

#### Installation client/serveur
```bash
# Cloner le dépôt
git clone https://github.com/monrepo.git
cd monrepo/server

# Installer les dépendances (si Maven est utilisé)
mvn clean install  

# Lancer le serveur
mvn --projects backend spring-boot:run 
```
⚠️ Assurez-vous que PostgreSQL est bien installé et que la base de données est configurée avec l’extension **pgvector**.

L'application est accessible via **http://localhost:8181** par défaut.

## Fonctionnalités
✅ Recherche d'images par similarité  
✅ Indexation des images via PostgreSQL et **pgvector**  

## Tests & Compatibilité

| **Composant** | **Systèmes d’exploitation testés** | **Navigateurs testés** |
|--------------|---------------------------------|----------------------|
| **Serveur** | Windows 10+, Ubuntu 20.04+, Debian Bookworm, macOS 11+ | N/A |
| **Client** | N/A | Safari, Google Chrome, Firefox |

## Contribution
💡 Si vous souhaitez contribuer :  
1. Forkez le projet  
2. Créez une nouvelle branche (`feature/ma_fonctionnalite`)  
3. Effectuez vos modifications et ajoutez des tests  
4. Ouvrez une **pull request** 🚀  

## Licence
📜 Ce projet est sous licence **MIT**.
