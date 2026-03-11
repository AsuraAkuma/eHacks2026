import { isPlatformBrowser } from "@angular/common";
import { AfterViewInit, Component, inject, PLATFORM_ID } from "@angular/core";

@Component({
    selector: 'app-background',
    template: `
        <div class="starfield"></div>
        <div class="grid-lines"></div>
    `,
    styleUrls: ['../../CSS/base.css', '../../CSS/background.css']
})
export class BackgroundComponent implements AfterViewInit {
    protected readonly platformId = inject(PLATFORM_ID);

    // Starfield Generation
    generateStarfield() {
        const container = document.querySelector('.starfield');
        if (!container) {
            console.error('Starfield container not found');
            return;
        };

        const starCount = 200;

        for (let i = 0; i < starCount; i++) {
            const star = document.createElement('div');
            star.className = 'star';

            const size = Math.random() * 3;
            const x = Math.random() * 100;
            const y = Math.random() * 100;
            const duration = Math.random() * 2 + 2;
            const delay = Math.random() * 2;

            star.style.width = size + 'px';
            star.style.height = size + 'px';
            star.style.left = x + '%';
            star.style.top = y + '%';
            star.style.animationDuration = duration + 's';
            star.style.animationDelay = delay + 's';

            container.appendChild(star);
        }
        // console.log('Starfield generated with', starCount, 'stars.');
    }
    onLoad(): void {
        try {
            this.generateStarfield();
        } catch (err) {
            console.error('Initialization error:', err);
        }

    }
    ngAfterViewInit(): void {
        if (isPlatformBrowser(this.platformId)) {
            this.onLoad();
        }

    }
}
