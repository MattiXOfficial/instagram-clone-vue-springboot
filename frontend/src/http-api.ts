// src/http-api.ts

import axios from 'axios';

// Type
export interface Image {
    id: number;
    name: string;
}
export interface Props {
    images: Image[];
    selectedImageId?: number | null;
}

export interface Data {
    file: string;
}

export interface Metadata {

    file: string;   // Nom du fichier
    id: string;       // id img
    size: string;   // Taille de l'image (par exemple : "1200x675")
    format: string; // Format de l'image (par exemple : "jpg")
}
export interface Comment {
    id: number;
    author: string;
    text: string;
}


// Fonction pour récupérer toutes les images
export async function getImages(): Promise<Image[]> { //promise image car async function
    try {
        const response = await axios.get('/images');
        return response.data;
    } catch (error) {
        console.error('Erreur getImages:', error);
        throw error;
    }
}

export async function getimgfordisplay(imageId: number): Promise<Blob> {
    try {
        const response = await axios.get(`/images/${imageId}`, { responseType: 'blob' });
        return response.data;
    } catch (error) {
        console.error('Erreur getimgfordisplay :', error);
        throw error;
    }
}
export async function deleteImageFromServer(imageId: number) {
    try {
        const response = await axios.delete(`/images/${imageId}`);
        return response;
    } catch (error: any) {
        if (error.response) {
            // si code erreur
            console.error('probleme serv : ', error.response.status);
            console.error('data : ', error.response.data);
        } else {
            console.error('erreur deleteImageFromServer', error);
        }
        throw error;
    }
}
export async function getSimilarImages(imageId: number, number: number, descriptor: string): Promise<Image[]> {
    try {
        const response = await axios.get(`/images/${imageId}/similar`, {
            params: { number, descriptor }
        });
        return response.data;
    } catch (error) {
        console.error('Erreur getSimilarImages :', error);
        throw error;
    }
}


export async function getMetadataForImage(imageId: number): Promise<Metadata | null> {
    try {
        const response = await axios.get('/images');
        const image = response.data.find((img: { id: number }) => img.id === imageId);  // Filtrer l'image par ID

        if (image) {
            return {
                file: image.name,
                id: image.id,
                size: image.size,
                format: image.format,
            };
        } else {
            return null;
        }
    } catch (error) {
        console.error('Erreur getMetadataForImage:', error);
        throw error;
    }
}

export async function getImageLikes(imageId: number): Promise<number> {
    try {
        const response = await axios.get(`/images/${imageId}/reactions`);
        console.log("Réponse du serveur pour getImageLikes :", response.data);

        if (Array.isArray(response.data) && response.data.length > 0) {
            return response.data[0].likes_count;
        }
        return 0;
    } catch (error) {
        console.error("Erreur getImageLikes : ", error);
        return 0;
    }
}


export async function getImageComment(imageId: number): Promise<Comment[]> {
    try {
        const response = await axios.get(`/images/${imageId}/reactions`);
        console.log("Réponse du serveur pour getImageComment :", response.data);

        if (Array.isArray(response.data) && response.data.length > 0) {
            // On extrait les commentaires du tableau de la réponse et on les renvoie
            return response.data[0].comments || [];  // Renvoie un tableau vide si `comments` est vide ou non défini
        }
        return [];  // Si aucun commentaire n'est trouvé
    } catch (error) {
        console.error("Erreur getImageComment : ", error);
        return [];  // En cas d'erreur, on renvoie un tableau vide
    }
}





export async function addLike(imageId: number) {
    try {
        const response = await axios.get(`/images/${imageId}/reactions_addlike`);
        console.log("rep apres ajout de like :", response.data);
        return response.data;
    } catch (error) {
        console.error("Erreur addLike : ", error);
        throw error;
    }
}


export async function removeLike(imageId: number) {
    try {
        const response = await axios.get(`/images/${imageId}/reactions_removelike`);
        return response.data;
    } catch (error) {
        console.error("Erreur removeLike : ", error);
        throw error;
    }
}