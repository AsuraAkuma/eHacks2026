import { Injectable } from "@angular/core";

@Injectable({ providedIn: 'root' })
export class FileUploadService {
    public async toBase64(file: File): Promise<string> {
        const filePromise = new Promise<string>((resolve, reject) => {
            if (file) {
                const reader = new FileReader();
                reader.onload = () => {
                    const base64String = reader.result as string;
                    resolve(base64String);
                };
                reader.onerror = () => {
                    reject(new Error('Failed to read file'));
                };
                reader.readAsDataURL(file);
            } else {
                resolve('');
            }
        });
        return filePromise;
    }
}