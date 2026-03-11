import { Injectable } from "@angular/core";

@Injectable({ providedIn: 'root' })
export class LoaderService {
    showLoader(): void {
        const loaderBackdrop = document.getElementById('loaderBackdrop');
        if (loaderBackdrop) {
            loaderBackdrop.style.display = 'flex';
        }
    }

    hideLoader(): void {
        const loaderBackdrop = document.getElementById('loaderBackdrop');
        const html = document.documentElement;
        html.style.overflowY = 'auto';
        if (loaderBackdrop) {
            loaderBackdrop.style.display = 'none';
        }
    }

    isLoaderShown(): boolean {
        const loaderBackdrop = document.getElementById('loaderBackdrop');
        return loaderBackdrop?.style.display === 'flex' || loaderBackdrop?.style.display === '';
    }
}