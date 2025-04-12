# Project L2A - Dev logiciel
--> Merci de lire en premier le fichier [Rendu_Final_L2A](/Rendu_Final_L2A.pdf)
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

🔹 **Google Gemini** :
- Un compte Google 
- Votre clé API Google
- [Configuration](#configuration-gemini)

🔹 **OpenAI Dall-E** :
- Un compte OpenAI payant permettant l'accés aux API 
- Votre clé API OpenAI 
- [Configuration](#configuration-openai)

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

### Configurations AI

## Configuration-Gemini
- Rendez vous [ici pour récuperer votre clé API Google](https://ai.google.dev/gemini-api/docs/api-key?hl=fr)
- Sur le site de google cliquez sur **Obtenir une clé API Gemini dans Google AI Studio**
- Une fois dans Google Studio AI, cliquez sur **Créer une clé API**
- Copié-Collé la clé dans API_KEY du fichier [GeminiService.java](./backend/src/main/java/pdl/backend/ai/GeminiService.java)
- Vous pouvez maintenant utiliser Gemini 2.0 Flash Experimental pour générer des images
- Pour plus d'informations sur la génération d'images via Gemini, consulter la Doc officiel de [Google](https://ai.google.dev/gemini-api/docs/image-generation?hl=fr) 

## Configuration-OpenAI
- ⚠️ Nécessite un compte payant pour utiliser les API de OpenAI
- Rendez vous [ici pour récuperer votre clé API OpenAI](https://platform.openai.com/api-keys)
- Sur le site de OpenAI cliquez sur **Create new secret key** en haut à droite de la page
- Renseignez le nom de votre clé (Optionnel)
- Cliquez sur Create secret Key
- Copié-Collé la clé dans API_KEY du fichier [OpenAIGenerator.java](./backend/src/main/java/pdl/backend/ai/OpenAIGenerator.java)
- Pour plus d'informations sur la génération d'images via Dall-E, consulter la Doc officiel de [OpenAI](https://platform.openai.com/docs/api-reference/images) 


## Cahier des besoins
<details>
  <summary>✅ Voir le cahier des Besoins</summary>
    
<details>
    <summary>✅ Besoin 1: Initialiser un ensemble d’images présentes sur le serveur</summary>
    Description : Lorsque le serveur est lancé, il doit charger toutes les images présentes à l’intérieur du dossier images et les indexer dans une base de données (cf. Besoin 3). Ce dossier
images doit exister à l’endroit où est lancé le serveur. Seuls les fichiers images correspondants
aux formats d’image reconnus doivent être traités. Les sous-dossiers du dossier images ne seront
pas traités.
Gestion d’erreurs : Si le dossier images n’existe pas depuis l’endroit où a été lancé le serveur,
une erreur explicite doit être levée.
Tests :        
      Lancement de l’exécutable depuis un environnement vide, une erreur doit se déclencher
indiquant que le dossier images n’est pas présent.
      Mise en place d’un dossier de test contenant des images aux formats reconnus ainsi que
des documents avec des extensions non-reconnues comme étant des images (e.g., .txt).
</details>

<details>
    <summary>✅ Besoin 2 : Gérer les images présentes sur le serveur</summary>
   Description : Le serveur gère un ensemble d’images. Il permet d’accéder aux données brutes
de chaque image ainsi qu’aux méta-données nécessaires aux réponses aux requêtes (identifiant,
nom de fichier, taille de l’image, format,...). Le serveur peut :
    accéder à une image via son identifiant,    
    supprimer une image via son identifiant,
    ajouter une image,construire la liste des images disponibles (composée uniquement des métadonnées).
Le serveur garantit la persistance des données : le dossier images contient à tout moment l’ensemble des images disponibles qui sont également indexées dans la base de données.
</details>
<details>
    <summary>✅ Besoin 3 : Indexer une image</summary>
Le serveur permet d’indexer une image c’est-à-dire d’ajouter dans une base de
données un enregistrement correspondant à l’image (identifiant et descripteur). Les descripteurs
supportés sont l’histogramme 2D Teinte/Saturation et l’histogramme 3D RGB de l’image.
</details>

<details>
    <summary>✅ Besoin 4 : Rechercher des images similaires à une image donnée</summary>
Le serveur permet de construire la liste des N images les plus similaires à une
image donnée pour un descripteur donné.
</details>

<details>
    <summary>✅ Besoin 5 : Transférer la liste des images existantes</summary>
Description : La liste des images présentes sur le serveur doit être envoyée par le serveur
lorsqu’il reçoit une requête GET à l’adresse /images.
Le résultat sera fourni au format JSON, sous la forme d’un tableau contenant pour chaque image
un objet avec les informations suivantes :
Id : L’identifiant auquel est accessible l’image (type long)
Name : Le nom du fichier qui a servi à construire l’image (type string)
Type : Le type de l’image (type org.springframework.http.MediaType)
Size : Une description de la taille de l’image, par exemple 640*480 pour une image de
640×480 pixels (type string)
Tests : Pour le dossier de tests spécifié dans Besoin 1, la réponse attendue doit être comparée à
la réponse reçue lors de l’exécution de la commande.
</details>

<details>
    <summary>✅ Besoin 6 : Ajouter une image</summary>
L’envoi d’une requête POST à l’adresse /images avec des données de type multimedia dans le corps de la requête doit ajouter une image à celles disponibles sur le serveur (voir
Besoin 2).
Gestion d’erreurs :
201 Created : La requête s’est bien exécutée et l’image est à présent sur le serveur.
415 Unsupported Media Type : La requête a été refusée car le serveur ne supporte pas le
format reçu (par exemple EXR).
</details>


<details>
    <summary>✅ Besoin 7 : Récupérer une image</summary>
Description : L’envoi d’une requête GET à une adresse de la forme /images/id doit renvoyer
l’image stockée sur le serveur avec l’identifiant id (entier positif). En cas de succès, l’image est
retournée dans le corps de la réponse.
Gestion d’erreurs :
200 OK : L’image a bien été récupérée.
404 Not Found : Aucune image existante avec l’identifiant id.
</details>

<details>
    <summary>✅ Besoin 8 : Supprimer une image</summary>
L’envoi d’une requête DELETE à une adresse de la forme /images/id doit effacer
l’image stockée avec l’identifiant id (entier positif). Voir Besoin 2.
Gestion d’erreurs :
200 OK : L’image a bien été effacée.
404 Not Found : Aucune image existante avec l’identifiant id.
</details>

<details>
    <summary>✅ Besoin 9 : Transférer la liste des images les plus similaires à une image donnée</summary>
Description : Lors d’une requête GET à une adresse de la forme
/images/id/similar?number=N&descriptor=DESCR le serveur envoie la liste des N
images les plus similaires à l’image d’identifiant id selon le descripteur DESCR.
Le résultat sera fourni au format JSON, sous la forme d’un tableau contenant les informations de
chaque image (comme pour le Besoin 5)
Gestion d’erreurs :
200 OK : La requête a bien été traitée.
400 Bad Request : La requête ne peut être traitée, par exemple si la valeur du paramètre
descriptor ne correspond pas à un descripteur disponible.
404 Not Found : Aucune image existante avec l’indice id.
</details>

<details>
    <summary>✅ Besoin 10 : Parcourir les images disponibles sur le serveur</summary>
L’utilisateur peut visualiser les images disponibles sur le serveur. La présentation
visuelle peut prendre la forme d’un carroussel ou d’une galerie d’images. On suggère que chaque
vignette contenant une image soit de taille fixe (relativement à la page affichée). Suivant la taille
de l’image initiale la vignette sera complètement remplie en hauteur ou en largeur.
</details>

<details>
    <summary>✅ Besoin 11 : Sélectionner une image et afficher les images similaires</summary>
Description : L’utilisateur peut cliquer sur la vignette correspondant à une image. L’image
est affichée sur la page. L’utilisateur peut visualiser les méta-données de l’image. L’utilisateur
peut choisir d’afficher les images similaires disponibles. Il peut préciser le nombre d’images
similaires à afficher et le descripteur utilisé pour la mesure de similarité. Pour chaque image
similaire est affiché un score de similarité.
</details>

<details>
    <summary>✅ Besoin 12 : Enregistrer une image sur disque</summary>
L’utilisateur peut sauvegarder dans son système de fichier une image chargée.
</details>

<details>
    <summary>✅ Besoin 13 : Ajouter une image aux images disponibles sur le serveur</summary>
Description : L’utilisateur peut ajouter une image choisie dans son système de fichier aux
images disponibles sur le serveur. Cet ajout est persistant (un fichier est ajouté côté serveur).
</details>

<details>
    <summary>✅ Besoin 14 : Supprimer une image</summary>
Le client peut choisir de supprimer une image préalablement sélectionnée. Elle
n’apparaîtra plus dans les images disponibles sur le serveur. Cette suppression est persistante (un
fichier est supprimé côté serveur).
</details>

<details>
    <summary>✅ Besoin 15 : Intégration continue</summary>
Description : Les outils de Gitlab permettant le développement partagé et l’intégration continue
seront utilisés pour :
— le versionnage,
— la gestion des tickets,
— la compilation de l’app
</details>

<details>
    <summary>✅ Besoin 16 : Compatibilité du serveur</summary>
La partie serveur de l’application sera écrite en Java (JDK 17) avec les bibliothèques suivantes :
— org.springframework.boot : version 3.2.x
— org.boofcv : version 1.1.2
— org.postgresql : version 42.7.1
— com.pgvector : version 0.1.4
La base de données utilisée sera PostgreSQL avec l’extension pgvector. Spring JDBC sera
utilisé pour faire le lien avec la base.
Le fonctionnement du serveur devra être éprouvé sur au moins un des environnements suivants :
— Windows ≥ 10
— Ubuntu ≥ 20.04
— Debian Bookworm
— MacOS ≥ 11
</details>

<details>
    <summary>✅ Besoin 17 : Compatibilité du client</summary>
Description : Le client sera écrit en TypeScript et s’appuiera sur la version 3.x du framework
Vue.js.
Le client devra être testé sur au moins l’un des navigateurs Web suivants, la version à utiliser
n’étant pas imposée :
— Safari
— Google Chrome
— Firefox
</details>

<details>
    <summary>✅ Besoin 18 : Documentation d’installation et de test</summary>
La racine du projet devra contenir un fichier README.md indiquant au moins les
informations suivantes :
— Système(s) d’exploitation sur lesquels votre serveur a été testé, voir Besoin 16.
— Navigateur(s) web sur lesquels votre client a été testé incluant la version de celui-ci, voir
Besoin 17.
</details> 
</details>

<details>
    <summary>⚠️ Besoin Custom </summary>
    <details>
    <summary>⚠️ Besoin Custom : Login</summary>
    nous avons implémenté à l'aide de spring-security une page de login/motdepasse
    permettant de sécuriser l'accès aux commentaires de notre site. les utilisateurs sont stockées
    dans la base de données avec leur mot de passe crypté pour éviter les fuites de données. 
    </details> 

<details>
    <summary>⚠️ Besoin Custom : Like/Comment</summary>
    nous avons implémenté les fonctionnalitées de like et commentaires
    permettant aux utilisateurs connectés d'intéragir avec les autres utilisateurs.  
</details> 
<details>
    <summary>⚠️ Besoin Custom : Refonte UI/UX</summary>
      Nous avons décider d'implémenter une nouvelle interface utilisateur, pour rendre plus facile
      la navigation et l'expérience sur notre site. Nous avon,s décidé d'implémenter une interface sobre
      et design. Nous avons utiliser une interface style 'bloc' pour délimiter les zones des images, des likes, des commentaires, et des IA génératives. Nous avons aussi désigné nos boutons pour avoir des couleurs un peu plus en corrélations avec leur utilité. Nous avons également implémenté un mode Sombre pour faciliter la vision de nos utilisateurs de la nuit. Nous avons aussi rajouté un carroussel au niveau de la galerie d'images pour une expérience plus fluide et intuitive.
      --> De plus vous pouvez toujours retrouver notre première interface dans la Branche V1.
</details> 

<details>
    <summary>⚠️ Besoin Custom : IA Générative</summary>
    Nous avons implémenté **Gemini 2.0 Flash Experimental** et **Dall-E 2**
    permettant aux utilisateurs de générer des images à partir de texte. Les utilisateurs 
    peuvent également si il le souhaite ajouter l'image généré dans la base de données 
    et donc la sauvegardé. [Configurations AI](#configurations-ai)  
</details> 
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
📜 Ce projet est sous licence **CC-BY**.
