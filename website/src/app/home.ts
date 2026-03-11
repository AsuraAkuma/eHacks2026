import { AfterViewInit, Component, inject, PLATFORM_ID, signal } from "@angular/core";
import { ScheduleTimelineItemComponent } from "./core/components/scheduleTimelineItem.component";
import { AuthService } from "./core/services/auth.service";
import { EventDetailsService } from "./core/services/eventDetails.service";
import { isPlatformBrowser, CommonModule, NgStyle } from "@angular/common";
import { RouterLink } from "@angular/router";
import { FetchService } from "./core/services/fetch.service";
import { FormsModule } from "@angular/forms";
import { GalleryService } from "./core/services/gallery.service";

@Component({
    selector: 'app-home',
    templateUrl: './home.html',
    styleUrls: ['./CSS/home.css', './CSS/base.css'],
    imports: [ScheduleTimelineItemComponent, RouterLink, FormsModule, NgStyle]
})
export class HomeComponent implements AfterViewInit {
    protected readonly title = signal('eHacks_2026');
    protected readonly auth = inject(AuthService);
    protected readonly eventDetails = inject(EventDetailsService);
    protected readonly platformId = inject(PLATFORM_ID);
    protected readonly galleryService = inject(GalleryService);
    get isLoggedIn(): boolean {
        return this.auth.isLoggedIn();
    }

    onLoad(): void {
        try {
            setupAccordions();
            setupNavigation();
            setupParallax();
            setupFormSubmission();
            setupScrollAnimations();
            setupResponsiveNav();
            setupButtonEffects();
            setupCardEffects();

            // Start spaceship animation
            setupSpaceship();

            // Fetch event details from API and setup accordions after
            this.eventDetails.fetchEventDetailsFromAPI().then(() => {
                setTimeout(() => setupAccordions(), 100);
            });
        } catch (err) {
            console.error('Initialization error:', err);
        }
    }

    ngAfterViewInit(): void {
        if (isPlatformBrowser(this.platformId)) {
            this.onLoad();
        }
    }

    sendEmail(e: Event) {
        e.preventDefault();

        const form = e.target as HTMLFormElement;
        const formData = new FormData(form);
        const data = {
            name: formData.get('name'),
            senderEmail: formData.get('email'),
            subject: formData.get('subject'),
            message: formData.get('message')
        }
        const fetchService = new FetchService();

        fetchService.customFetch('sendEmail', data, 'POST').then(async (response) => {
            return response.json();
        }).catch((error) => {
            console.error('Error sending email:', error);
        });
    }

    selectGalleryImage(index: number): void {
        this.galleryService.setCurrentIndex(index);
    }

}

// Accordion Toggle
function setupAccordions() {
    const accordionHeaders = document.querySelectorAll('.accordion-header');

    accordionHeaders.forEach(header => {
        header.addEventListener('click', function (e: Event) {
            const item = (e.target as HTMLElement).parentElement;

            // Close other items
            document.querySelectorAll('.accordion-item').forEach(otherItem => {
                if (otherItem !== item && otherItem.classList.contains('active')) {
                    otherItem.classList.remove('active');
                }
            });

            // Toggle current item
            item?.classList.toggle('active');
        });
    });
}

// Smooth Scroll Navigation
function setupNavigation() {
    const navLinks = document.querySelectorAll('.header-nav-link');

    navLinks.forEach(link => {
        link.addEventListener('click', function (e: Event) {
            const href = (e.target as HTMLElement).getAttribute('href');
            if (href?.startsWith('#')) {
                e.preventDefault();
                const target = document.querySelector(href);
                if (target) {
                    target.scrollIntoView({ behavior: 'smooth' });
                }
            }
        });
    });
}

// Parallax Scroll Effect
let scrollY = 0;

function setupParallax() {
    const streaks = document.querySelector('.hero-streaks') as HTMLElement;
    if (!streaks) return;

    window.addEventListener('scroll', function () {
        scrollY = window.scrollY;
        if (streaks) {
            streaks.style.transform = `translateY(${scrollY * 0.5}px)`;
        }
    });
}

// Form Submission
function setupFormSubmission() {
    const contactForm = document.querySelector('.contact-form') as HTMLFormElement;
    if (!contactForm) return;

    const submitButton = contactForm.querySelector('.form-submit') as HTMLButtonElement;

    contactForm.addEventListener('submit', function (e) {
        e.preventDefault();

        // Add click animation
        submitButton.style.transform = 'scale(0.95)';

        setTimeout(() => {
            submitButton.style.transform = 'scale(1)';
        }, 100);

        // Show success message
        const formData = new FormData(this);
        // console.log('Form submitted:', Object.fromEntries(formData));

        // Reset form
        this.reset();

        // Show temporary success message
        const originalText = submitButton.textContent;
        submitButton.textContent = 'Message Sent!';
        submitButton.style.borderColor = 'var(--neon-cyan)';
        submitButton.style.color = 'var(--neon-cyan)';

        setTimeout(() => {
            submitButton.textContent = originalText;
            submitButton.style.borderColor = '';
            submitButton.style.color = '';
        }, 2000);
    });
}

// Intersection Observer for scroll animations
function setupScrollAnimations() {
    const observerOptions = {
        threshold: 0.1,
        rootMargin: '0px 0px -100px 0px'
    };

    const observer = new IntersectionObserver(function (entries) {
        entries.forEach((entry: IntersectionObserverEntry) => {
            if (entry.isIntersecting) {
                const target = entry.target as HTMLElement;
                target.style.opacity = '1';
                target.style.transform = 'translateY(0)';
            }
        });
    }, observerOptions);

    // Observe all sections
    document.querySelectorAll('.section').forEach((section) => {
        const elem = section as HTMLElement;
        elem.style.opacity = '0';
        elem.style.transform = 'translateY(20px)';
        elem.style.transition = 'opacity 0.6s ease-out, transform 0.6s ease-out';
        observer.observe(elem);
    });
}

// Responsive Navigation
function setupResponsiveNav() {
    const header = document.querySelector('.header') as HTMLElement;

    // Add responsive behavior if needed
    let lastScrollTop = 0;

    window.addEventListener('scroll', () => {
        let scrollTop = window.scrollY;

        if (scrollTop > 100 && scrollTop > lastScrollTop) {
            // Scrolling down
            header.style.boxShadow = '0 0 40px rgba(0, 255, 224, 0.4)';
        } else {
            // Scrolling up
            header.style.boxShadow = '0 0 30px rgba(0, 255, 224, 0.2)';
        }

        lastScrollTop = scrollTop;
    });
}

// Button Hover Effects
function setupButtonEffects() {
    const buttons = document.querySelectorAll('.btn, .form-submit, .header-user-button');

    buttons.forEach(button => {
        button.addEventListener('mouseenter', function (e) {
            const target = e.currentTarget as HTMLElement;
            target.style.transform = 'translateY(-3px)';
        });

        button.addEventListener('mouseleave', function (e) {
            const target = e.currentTarget as HTMLElement;
            target.style.transform = 'translateY(0)';
        });
    });
}

// Card Hover Effects
function setupCardEffects() {
    const cards = document.querySelectorAll('.detail-card, .sponsor-card, .timeline-content');

    cards.forEach(card => {
        card.addEventListener('mouseenter', function (e) {
            const target = e.currentTarget as HTMLElement;
            target.style.transform = 'scale(1.02)';
        });

        card.addEventListener('mouseleave', function (e) {
            const target = e.currentTarget as HTMLElement;
            target.style.transform = 'scale(1)';
        });
    });
}

// Spaceship animation along the document border with fading trail and emoji
function setupSpaceship() {
    const ship = document.getElementById('spaceship') as HTMLElement;
    if (!ship) return;

    ship.textContent = '🚀';
    ship.style.transform = 'translate(-50%, -50%)';

    // Clean up any previous trail/animation to allow reset when navigating home
    const existingTrail = document.querySelector('.spaceship-trail') as HTMLElement | null;
    if (existingTrail) {
        existingTrail.remove();
    }
    if ((setupSpaceship as any)._rafId) {
        cancelAnimationFrame((setupSpaceship as any)._rafId);
    }
    // reset dot state
    (setupSpaceship as any)._dotState = undefined;

    const trail = document.createElement('div') as HTMLElement;
    trail.className = 'spaceship-trail';
    document.body.appendChild(trail);

    const margin = 12; // px

    let docW = document.documentElement.scrollWidth;
    let docH = document.documentElement.scrollHeight;
    let perimeter = 2 * (docW + docH - 4 * margin);

    // Desired visual speed in pixels per second (constant across sizes)
    const speedPxPerSec = 120;
    const speedPxPerMs = speedPxPerSec / 1000; // px per ms
    let loopDuration = perimeter / Math.max(speedPxPerMs, 0.0001); // ms for full loop

    function updateSize(resetStart = false) {
        const now = performance.now();
        const oldLoop = loopDuration;
        // compute current progress t relative to old loop so we can preserve it
        const prevT = oldLoop > 0 ? (((now - start) % oldLoop) / oldLoop) : 0;

        docW = document.documentElement.scrollWidth;
        docH = document.documentElement.scrollHeight;
        perimeter = Math.max(1, 2 * (docW + docH - 4 * margin));
        loopDuration = perimeter / Math.max(speedPxPerMs, 0.0001);

        if (resetStart) {
            // when resizing we can reset to avoid visual jumps
            start = now;
        } else {
            // preserve current fractional progress when called on scroll
            start = now - prevT * loopDuration;
        }
    }

    window.addEventListener('resize', () => updateSize(true));
    window.addEventListener('scroll', () => updateSize(false));

    // Returns document-space coordinates for progress t in [0,1)
    function pointOnBorder(t: number): { x: number; y: number; angle: number } {
        let dist = (t % 1) * perimeter;

        const topLen = docW - 2 * margin;
        if (dist <= topLen) return { x: margin + dist, y: margin, angle: 45 };
        dist -= topLen;

        const rightLen = docH - 2 * margin;
        if (dist <= rightLen) return { x: docW - margin, y: margin + dist, angle: 135 };
        dist -= rightLen;

        const bottomLen = docW - 2 * margin;
        if (dist <= bottomLen) return { x: docW - margin - dist, y: docH - margin, angle: 225 };
        dist -= bottomLen;

        return { x: margin, y: docH - margin - dist, angle: 315 };
    }

    let start = performance.now();

    // store ref for cleanup / reset
    (setupSpaceship as any)._trailRef = trail;

    function step(now: number) {
        const elapsed = (now - start) % loopDuration;
        const t = elapsed / loopDuration; // 0..1

        const p = pointOnBorder(t);

        const vx = p.x - window.scrollX;
        const vy = p.y - window.scrollY;

        ship.style.left = vx + 'px';
        ship.style.top = vy + 'px';
        ship.style.transform = `translate(-50%, -50%) rotate(${p.angle}deg)`;

        // Emit trail dots behind the ship using a short previous position to align
        // and rate-limit generation to avoid congestion on small screens.
        if (typeof (setupSpaceship as any)._dotState === 'undefined') {
            (setupSpaceship as any)._dotState = { lastDotTime: 0 };
        }
        const state = (setupSpaceship as any)._dotState as { lastDotTime: number };
        const minDotInterval = 90; // ms between dots
        const spawnProb = 0.12; // lower spawn probability
        const maxDots = 60;

        if (Math.random() < spawnProb && (now - state.lastDotTime) > minDotInterval) {
            state.lastDotTime = now;
            const dot = document.createElement('div') as HTMLElement;
            dot.className = 'trail-dot' + (Math.random() < 0.5 ? ' small' : '');

            // choose a small t-delta proportional to perimeter so it's a short step
            const tDelta = Math.min(0.02, 10 / Math.max(perimeter, 1));
            const pPrev = pointOnBorder((t - tDelta + 1) % 1);
            let dirX = p.x - pPrev.x;
            let dirY = p.y - pPrev.y;
            const len = Math.sqrt(dirX * dirX + dirY * dirY);
            const behind = 12; // px behind the ship

            let bx: number, by: number;
            if (len > 0.001) {
                dirX /= len; dirY /= len;
                bx = p.x - dirX * behind;
                by = p.y - dirY * behind;
            } else {
                // fallback to angle-based offset
                const angleRad = p.angle * Math.PI / 180;
                bx = p.x - Math.cos(angleRad) * behind;
                by = p.y - Math.sin(angleRad) * behind;
            }

            // use fixed positioning (we already subtract scroll to get viewport coords)
            dot.style.position = 'fixed';
            dot.style.left = (bx - window.scrollX) + 'px';
            dot.style.top = (by - window.scrollY) + 'px';
            trail.appendChild(dot);

            // cap the number of dots to avoid buildup
            while (trail.childElementCount > maxDots) {
                trail.removeChild(trail.firstElementChild as Element);
            }

            requestAnimationFrame(() => {
                dot.style.transform = 'translate(-50%, -50%) scale(0.6)';
                dot.style.opacity = '0';
            });

            setTimeout(() => { if (dot.parentNode) dot.parentNode.removeChild(dot); }, 2000);
        }

        (setupSpaceship as any)._rafId = requestAnimationFrame(step);
    }

    (setupSpaceship as any)._rafId = requestAnimationFrame(step);
}

