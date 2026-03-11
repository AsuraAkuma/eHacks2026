import { Injectable, Inject } from '@angular/core';
import { DOCUMENT } from '@angular/common';

@Injectable({
    providedIn: 'root'
})
export class StructuredDataService {
    constructor(@Inject(DOCUMENT) private document: Document) { }

    /**
     * Add JSON-LD structured data to the page
     */
    insertSchema(schema: Record<string, any>, id: string = 'structured-data'): void {
        let script: HTMLScriptElement | null = this.document.getElementById(id) as HTMLScriptElement;

        if (!script) {
            script = this.document.createElement('script');
            script.type = 'application/ld+json';
            script.id = id;
            this.document.head.appendChild(script);
        }

        script.textContent = JSON.stringify(schema);
    }

    /**
     * Remove structured data from the page
     */
    removeSchema(id: string = 'structured-data'): void {
        const script = this.document.getElementById(id);
        if (script) {
            script.remove();
        }
    }

    /**
     * Get Event schema for eHacks 2026
     */
    getEventSchema(): Record<string, any> {
        return {
            "@context": "https://schema.org",
            "@type": "Event",
            "name": "eHacks 2026",
            "description": "Southern Illinois University Edwardsville's annual 36-hour student hackathon. Explore, innovate, and compete with students from across the St. Louis area.",
            "startDate": "2026-03-06T18:00:00-06:00",
            "endDate": "2026-03-08T06:00:00-06:00",
            "eventStatus": "https://schema.org/EventScheduled",
            "eventAttendanceMode": "https://schema.org/OfflineEventAttendanceMode",
            "location": {
                "@type": "Place",
                "name": "Southern Illinois University Edwardsville",
                "address": {
                    "@type": "PostalAddress",
                    "streetAddress": "1 Hairpin Dr",
                    "addressLocality": "Edwardsville",
                    "addressRegion": "IL",
                    "postalCode": "62026",
                    "addressCountry": "US"
                }
            },
            "image": [
                "https://ehacks.cs.siue.edu/assets/logo.png"
            ],
            "organizer": {
                "@type": "Organization",
                "name": "SIUE eHacks Team",
                "url": "https://ehacks.cs.siue.edu"
            },
            "offers": {
                "@type": "Offer",
                "url": "https://ehacks.cs.siue.edu/register",
                "price": "0",
                "priceCurrency": "USD",
                "availability": "https://schema.org/InStock",
                "validFrom": "2025-12-01T00:00:00-06:00"
            },
            "performer": {
                "@type": "EducationalOrganization",
                "name": "Southern Illinois University Edwardsville"
            }
        };
    }

    /**
     * Get Organization schema
     */
    getOrganizationSchema(): Record<string, any> {
        return {
            "@context": "https://schema.org",
            "@type": "Organization",
            "name": "eHacks - SIUE Hackathon",
            "url": "https://ehacks.cs.siue.edu",
            "logo": "https://ehacks.cs.siue.edu/assets/ehacks-logo.png",
            "description": "SIUE's annual student hackathon promoting innovation, creativity, and collaboration.",
            "sameAs": [
                // Add social media links when available
                // "https://twitter.com/ehacks",
                // "https://www.facebook.com/ehacks",
                // "https://www.instagram.com/ehacks"
            ],
            "contactPoint": {
                "@type": "ContactPoint",
                "contactType": "Customer Support",
                "email": "ehacks@siue.edu"
            }
        };
    }

    /**
     * Get BreadcrumbList schema
     */
    getBreadcrumbSchema(items: Array<{ name: string; url: string }>): Record<string, any> {
        return {
            "@context": "https://schema.org",
            "@type": "BreadcrumbList",
            "itemListElement": items.map((item, index) => ({
                "@type": "ListItem",
                "position": index + 1,
                "name": item.name,
                "item": item.url
            }))
        };
    }

    /**
     * Get FAQ schema
     */
    getFAQSchema(faqs: Array<{ question: string; answer: string }>): Record<string, any> {
        return {
            "@context": "https://schema.org",
            "@type": "FAQPage",
            "mainEntity": faqs.map(faq => ({
                "@type": "Question",
                "name": faq.question,
                "acceptedAnswer": {
                    "@type": "Answer",
                    "text": faq.answer
                }
            }))
        };
    }

    /**
     * Get EducationalEvent schema
     */
    getEducationalEventSchema(): Record<string, any> {
        return {
            "@context": "https://schema.org",
            "@type": "EducationalEvent",
            "name": "eHacks 2026 - Student Hackathon",
            "description": "36-hour coding competition and learning experience for college students",
            "startDate": "2026-03-06T18:00:00-06:00",
            "endDate": "2026-03-08T06:00:00-06:00",
            "location": {
                "@type": "Place",
                "name": "Southern Illinois University Edwardsville",
                "address": {
                    "@type": "PostalAddress",
                    "addressLocality": "Edwardsville",
                    "addressRegion": "IL",
                    "addressCountry": "US"
                }
            },
            "educationalLevel": "College/University",
            "inLanguage": "en-US",
            "teaches": [
                "Programming",
                "Software Development",
                "Team Collaboration",
                "Innovation",
                "Problem Solving"
            ]
        };
    }

    /**
     * Get WebSite schema with search action
     */
    getWebSiteSchema(): Record<string, any> {
        return {
            "@context": "https://schema.org",
            "@type": "WebSite",
            "name": "eHacks 2026",
            "url": "https://ehacks.cs.siue.edu",
            "potentialAction": {
                "@type": "SearchAction",
                "target": {
                    "@type": "EntryPoint",
                    "urlTemplate": "https://ehacks.cs.siue.edu/teams?search={search_term_string}"
                },
                "query-input": "required name=search_term_string"
            }
        };
    }
}
