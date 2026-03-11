import { Injectable } from "@angular/core";
import { signal, WritableSignal } from "@angular/core";
import { FetchService } from "./fetch.service";

@Injectable({ providedIn: 'root' })
export class GalleryService {
    private imageFilenames: WritableSignal<string[]> = signal([]);
    private currentIndex: number = 0;
    private fetchService: FetchService = new FetchService();

    constructor() {
        // fetch images from the server; fall back safely if response is not JSON
        this.fetchService.customFetch('images')
            .then(async (response) => {
                const contentType = response.headers.get('content-type') || '';
                if (!response.ok || !contentType.includes('application/json')) {
                    return { data: [] as string[] };
                }
                return await response.json();
            })
            .then((data: { data: string[] }) => {
                this.imageFilenames.set(Array.isArray(data?.data) ? data.data : []);
            })
            .catch(error => {
                console.error('Error fetching gallery images:', error);
                this.imageFilenames.set([]);
            });
    }

    public getGalleryImage(index: number): string | null {
        const filenames = this.imageFilenames();
        if (index < 0 || index >= filenames.length) {
            return null;
        }
        const baseUrl = typeof window !== 'undefined' && window.location.hostname === 'localhost'
            ? 'http://localhost:5507/api/images/'
            : 'https://ehacks.kurosan.dev/api/images/';
        return baseUrl + filenames[index];
    }

    public getNextImageSrc(): string | null {
        const filenames = this.imageFilenames();
        this.currentIndex = (this.currentIndex + 1 >= filenames.length) ? 0 : this.currentIndex + 1;
        return this.getGalleryImage(this.currentIndex);
    }

    public getPreviousImageSrc(): string | null {
        const filenames = this.imageFilenames();
        this.currentIndex = (this.currentIndex - 1 < 0) ? filenames.length - 1 : this.currentIndex - 1;
        return this.getGalleryImage(this.currentIndex);
    }

    public getCurrentIndex(): number {
        return this.currentIndex;
    }

    public setCurrentIndex(index: number): void {
        const filenames = this.imageFilenames();
        if (index >= 0 && index < filenames.length) {
            this.currentIndex = index;
        }
    }

    public getTotalImages(): number {
        return this.imageFilenames().length;
    }

    public getAllImageSrcs(): string[] {
        return this.imageFilenames().map(filename => {
            const baseUrl = typeof window !== 'undefined' && window.location.hostname === 'localhost'
                ? 'http://localhost:5507/api/images/'
                : 'https://ehacks.kurosan.dev/api/images/';
            return baseUrl + filename;
        });
    }
}