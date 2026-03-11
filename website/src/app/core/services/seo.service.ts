import { Injectable, inject } from '@angular/core';
import { Meta, Title } from '@angular/platform-browser';
import { Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs/operators';

export interface SEOConfig {
    title: string;
    description: string;
    keywords: string[];
    ogTitle?: string;
    ogDescription?: string;
    ogImage?: string;
    ogUrl?: string;
    twitterCard?: string;
    canonicalUrl?: string;
}

@Injectable({
    providedIn: 'root'
})
export class SEOService {
    private readonly meta = inject(Meta);
    private readonly titleService = inject(Title);
    private readonly router = inject(Router);

    private readonly baseUrl = 'https://ehacks.cs.siue.edu'; // Update with your actual domain
    private readonly defaultImage = '/assets/logo.png'; // Create this image
    private readonly siteName = 'eHacks 2026';

    private readonly pageConfigs: Map<string, SEOConfig> = new Map([
        ['/', {
            title: 'eHacks 2026 - SIUE\'s Annual Student Hackathon | March 6-8, 2026',
            description: 'Join eHacks 2026, Southern Illinois University Edwardsville\'s premier 36-hour hackathon. Compete, innovate, and network with students from across the St. Louis area. Register now for March 6-8, 2026!',
            keywords: [
                'eHacks 2026',
                'SIUE hackathon',
                'Southern Illinois University hackathon',
                'St. Louis hackathon',
                'college hackathon Illinois',
                'student coding competition',
                '36-hour hackathon',
                'Edwardsville tech event',
                'programming competition',
                'innovation challenge',
                'tech hackathon',
                'student technology event',
                'coding marathon',
                'hackathon March 2026'
            ]
        }],
        ['/register', {
            title: 'Register for eHacks 2026 | SIUE Hackathon Registration',
            description: 'Sign up for eHacks 2026! Register now for SIUE\'s premier 36-hour hackathon happening March 6-8. Free registration for students. Limited spots available.',
            keywords: [
                'eHacks registration',
                'register for hackathon',
                'hackathon signup',
                'join eHacks 2026',
                'SIUE hackathon registration',
                'student hackathon application',
                'hackathon participant signup',
                'free hackathon registration',
                'college hackathon signup',
                'tech event registration'
            ]
        }],
        ['/login', {
            title: 'Login to eHacks 2026 | Participant Dashboard',
            description: 'Access your eHacks 2026 participant dashboard. Track your team progress, view challenges, and manage your hackathon experience.',
            keywords: [
                'eHacks login',
                'participant dashboard login',
                'hackathon account access',
                'eHacks participant portal',
                'hackathon team login',
                'student portal access'
            ]
        }],
        ['/dashboard', {
            title: 'Dashboard - eHacks 2026 | Track Your Progress',
            description: 'Your eHacks 2026 participant dashboard. Monitor team rankings, complete challenges, track points, and manage your profile during the hackathon.',
            keywords: [
                'hackathon dashboard',
                'eHacks participant portal',
                'hackathon challenges',
                'team points tracking',
                'hackathon progress',
                'competition tracking',
                'team rankings',
                'challenge completion'
            ]
        }],
        ['/teams', {
            title: 'Teams - eHacks 2026 | View Participating Teams',
            description: 'Browse all participating teams at eHacks 2026. Find teammates, explore projects, and discover collaboration opportunities.',
            keywords: [
                'eHacks teams',
                'hackathon teams',
                'view hackathon participants',
                'find hackathon team',
                'join hackathon team',
                'team collaboration',
                'hackathon networking',
                'team formation',
                'student teams'
            ]
        }],
        ['/sponsors', {
            title: 'Sponsor eHacks 2026 | SIUE Hackathon Partnership Opportunities',
            description: 'Partner with eHacks 2026 and connect with top student talent. Multiple sponsorship tiers available. Gain brand visibility, recruit talent, and support innovation.',
            keywords: [
                'hackathon sponsorship',
                'sponsor student hackathon',
                'eHacks sponsors',
                'corporate hackathon sponsorship',
                'tech event sponsorship Illinois',
                'university hackathon partnership',
                'student talent recruitment',
                'tech recruitment event',
                'brand visibility hackathon',
                'corporate partnership opportunities'
            ]
        }],
        ['/reset-password', {
            title: 'Reset Password - eHacks 2026',
            description: 'Reset your eHacks 2026 account password to regain access to your participant dashboard.',
            keywords: [
                'reset eHacks password',
                'hackathon account recovery',
                'password reset'
            ]
        }],
        ['/join-team', {
            title: 'Join Team - eHacks 2026',
            description: 'Join a team at eHacks 2026. Collaborate with talented students and compete together.',
            keywords: [
                'join hackathon team',
                'hackathon team formation',
                'find teammates for hackathon',
                'collaborative coding team'
            ]
        }]
    ]);

    constructor() {
        // Update meta tags on route changes
        this.router.events.pipe(
            filter(event => event instanceof NavigationEnd)
        ).subscribe(() => {
            this.updateMetaTags(this.router.url);
        });
    }

    updateMetaTags(route: string): void {
        const config = this.pageConfigs.get(route) || this.getDefaultConfig();

        // Set title
        this.titleService.setTitle(config.title);

        // Set meta description
        this.meta.updateTag({ name: 'description', content: config.description });

        // Set keywords
        this.meta.updateTag({ name: 'keywords', content: config.keywords.join(', ') });

        // Set Open Graph tags
        this.meta.updateTag({ property: 'og:title', content: config.ogTitle || config.title });
        this.meta.updateTag({ property: 'og:description', content: config.ogDescription || config.description });
        this.meta.updateTag({ property: 'og:image', content: config.ogImage || this.defaultImage });
        this.meta.updateTag({ property: 'og:url', content: config.ogUrl || `${this.baseUrl}${route}` });
        this.meta.updateTag({ property: 'og:type', content: 'website' });
        this.meta.updateTag({ property: 'og:site_name', content: this.siteName });

        // Set Twitter Card tags
        this.meta.updateTag({ name: 'twitter:card', content: config.twitterCard || 'summary_large_image' });
        this.meta.updateTag({ name: 'twitter:title', content: config.ogTitle || config.title });
        this.meta.updateTag({ name: 'twitter:description', content: config.ogDescription || config.description });
        this.meta.updateTag({ name: 'twitter:image', content: config.ogImage || this.defaultImage });

        // Set canonical URL
        this.updateCanonicalUrl(config.canonicalUrl || `${this.baseUrl}${route}`);

        // Additional SEO tags
        this.meta.updateTag({ name: 'robots', content: 'index, follow' });
        this.meta.updateTag({ name: 'author', content: 'SIUE eHacks Team' });
        this.meta.updateTag({ name: 'viewport', content: 'width=device-width, initial-scale=1' });
        this.meta.updateTag({ httpEquiv: 'Content-Type', content: 'text/html; charset=utf-8' });
    }

    private updateCanonicalUrl(url: string): void {
        let link: HTMLLinkElement | null = document.querySelector('link[rel="canonical"]');
        if (!link) {
            link = document.createElement('link');
            link.setAttribute('rel', 'canonical');
            document.head.appendChild(link);
        }
        link.setAttribute('href', url);
    }

    private getDefaultConfig(): SEOConfig {
        return {
            title: 'eHacks 2026 - SIUE Student Hackathon',
            description: 'Southern Illinois University Edwardsville\'s annual student hackathon. Join us for 36 hours of innovation, competition, and networking.',
            keywords: [
                'eHacks',
                'hackathon',
                'SIUE',
                'student event',
                'coding competition',
                'programming',
                'innovation'
            ]
        };
    }

    // Method to update meta tags for specific pages dynamically
    setCustomMetaTags(config: SEOConfig): void {
        this.titleService.setTitle(config.title);
        this.meta.updateTag({ name: 'description', content: config.description });
        this.meta.updateTag({ name: 'keywords', content: config.keywords.join(', ') });

        if (config.ogTitle) {
            this.meta.updateTag({ property: 'og:title', content: config.ogTitle });
        }
        if (config.ogDescription) {
            this.meta.updateTag({ property: 'og:description', content: config.ogDescription });
        }
        if (config.ogImage) {
            this.meta.updateTag({ property: 'og:image', content: config.ogImage });
        }
    }
}
