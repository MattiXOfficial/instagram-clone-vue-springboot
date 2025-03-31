// src/http-api.ts

import axios from 'axios';

// Type
export interface Image {
    id: number;
    name: string;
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
        const response = await axios.get('/images');  // Récupérer toutes les images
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

export async function getImageReacts(imageId: number) {
    try {
        const response = await axios.get(`/images/${imageId}/reacts`);
        return response.data;
    } catch (error) {
        console.error("Erreur getImageReact : ", error);
        throw error;
    }
}