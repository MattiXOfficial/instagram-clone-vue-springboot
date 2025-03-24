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
    file: string;
}

// Fonction pour récupérer toutes les images
export async function getImages(): Promise<Image[]> { //promise image car async function
    try {
        const response = await axios.get('/images');
        return response.data;
    } catch (error) {
        console.error('Erreur lors du chargement des images:', error);
        throw error;
    }
}

export async function getimgfordisplay(imageId: number): Promise<Blob> {
    try {
        const response = await axios.get(`/images/${imageId}`, { responseType: 'blob' });
        return response.data;
    } catch (error) {
        console.error('Erreur chargement données image:', error);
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
            console.error('erreur inconnu', error);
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
        console.error('Erreur lors de la récupération des images similaires:', error);
        throw error;
    }
}


export async function getMetadataForImage(imageId: number): Promise<Metadata> {
    try {
        const response = await axios.get(`/images/${imageId}/metadata`);
        return response.data;
    } catch (error) {
        console.error('Erreur lors de la récupération des métadonnées:', error);
        throw error;
    }
}