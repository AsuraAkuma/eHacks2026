import { Injectable, signal, WritableSignal, Signal } from '@angular/core';
import { FetchService } from './fetch.service';
type _ScheduleItem = {
    id: number;
    title: string;
    dateTime: string;
}
type _Sponsor = {
    id: number;
    name: string;
    logoUrl: string;
    sponsorLevel: string;
}
type _FAQItem = {
    id: number;
    question: string;
    answer: string;
}
@Injectable({ providedIn: 'root' })
export class EventDetailsService {
    private isFetching = false;
    private readonly _eventDate: WritableSignal<string> = signal('');
    readonly eventDate: Signal<string> = this._eventDate;
    private readonly _eventLocation: WritableSignal<string> = signal('');
    readonly eventLocation: Signal<string> = this._eventLocation;
    private readonly _eventHost: WritableSignal<string> = signal('');
    readonly eventHost: Signal<string> = this._eventHost;
    private readonly _scheduleItems: WritableSignal<Array<_ScheduleItem>> = signal([
        // { title: 'Opening Ceremony', dateTime: 'November 15, 9:00 AM' },
    ]);
    readonly scheduleItems: Signal<Array<_ScheduleItem>> = this._scheduleItems;
    private readonly _sponsors: WritableSignal<Array<_Sponsor>> = signal([
        // { name: 'TechCorp', logoUrl: 'assets/sponsors/techcorp.png', sponsorLevel: 3 },
    ]);
    readonly sponsorsList: Signal<Array<_Sponsor>> = this._sponsors;
    private readonly _faqItems: WritableSignal<Array<_FAQItem>> = signal([
        // { question: 'What is eHacks?', answer: 'eHacks is a hackathon event...' },
    ]);
    readonly faqItems: Signal<Array<_FAQItem>> = this._faqItems;
    private fetchService: FetchService = new FetchService();
    private readonly _needTransportCount: WritableSignal<number> = signal(0);
    readonly needTransportCount: Signal<number> = this._needTransportCount;
    private readonly _shirtCutOffDate: WritableSignal<Date> = signal(new Date('February 15, 2026 00:00:00 UTC'));
    readonly shirtCutOffDate: Signal<Date> = this._shirtCutOffDate;
    readonly transportLimit: number = 0;
    setEventDate(value: string): void {
        this._eventDate.set(value);
    }
    setEventLocation(value: string): void {
        this._eventLocation.set(value);
    }
    setEventHost(value: string): void {
        this._eventHost.set(value);
    }
    addScheduleItem(item: _ScheduleItem): void {
        this._scheduleItems.update(items => [...items, item]);
    }
    addSponsor(sponsor: _Sponsor): void {
        this._sponsors.update(sponsors => [...sponsors, sponsor]);
    }
    addFAQItem(faqItem: _FAQItem): void {
        this._faqItems.update(faqs => [...faqs, faqItem]);
    }
    clearScheduleItems(): void {
        this._scheduleItems.set([]);
    }
    clearSponsors(): void {
        this._sponsors.set([]);
    }
    clearFAQItems(): void {
        this._faqItems.set([]);
    }
    public isShirtOrderClosed(): boolean {
        const now = new Date();
        return now > this._shirtCutOffDate();
    }
    public isTransportAvailable(): boolean {
        return this._needTransportCount() < this.transportLimit;
    }
    public async fetchEventDetailsFromAPI(): Promise<void> {
        // Only fetch once - if data already exists, return
        if (this._scheduleItems().length > 0 || this._sponsors().length > 0 || this._faqItems().length > 0) {
            return;
        }

        try {

            // Simulate fetching data from an API
            const fetchedDate = 'November 15-17, 2024';
            const fetchedLocation = 'Southern Illinois University Edwardsville';
            const fetchedHost = 'eHacks Community';
            const fetchedScheduleItems: Array<_ScheduleItem> = [
                { id: 1, title: 'Opening Ceremony', dateTime: 'November 15, 9:00 AM' },
                { id: 2, title: 'Hackathon Begins', dateTime: 'November 15, 10:00 AM' },
                { id: 3, title: 'Workshops', dateTime: 'November 15-16' },
                { id: 4, title: 'Project Submission', dateTime: 'November 17, 3:00 PM' },
                { id: 5, title: 'Closing Ceremony & Awards', dateTime: 'November 17, 5:00 PM' },
            ];
            const fetchedSponsors: Array<_Sponsor> = [];
            const fetchedFAQItems: Array<_FAQItem> = [
                { id: 1, question: 'What is eHacks?', answer: 'eHacks is a hackathon event where students collaborate to create innovative projects over a weekend.' },
                { id: 2, question: 'Who can participate?', answer: 'All students interested in technology and innovation are welcome to participate.' },
                { id: 3, question: 'What should I bring?', answer: 'Bring your laptop, charger, and any other tools you might need for development.' },
            ];
            // Fetch eventDetails
            const eventDetailsReq = await this.fetchService.customFetch('eventDetails');
            const eventDetails = (await eventDetailsReq.json()).data;
            // console.log('Fetched event details from API:', eventDetails);
            // Update signals with fetched data
            const months = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
            this.setEventDate(`${months[new Date(eventDetails.eventStartDate).getMonth()]} ${new Date(eventDetails.eventStartDate).getDate()} - ${months[new Date(eventDetails.eventEndDate).getMonth()]} ${new Date(eventDetails.eventEndDate).getDate()}, ${new Date(eventDetails.eventEndDate).getFullYear()}` || fetchedDate);
            this.setEventLocation(eventDetails.eventLocation || fetchedLocation);
            this.setEventHost(eventDetails.eventHost || fetchedHost);
            // Fetch schedule items
            const scheduleReq = await this.fetchService.customFetch('schedule');
            const scheduleItems = (await scheduleReq.json()).data;
            // console.log('Fetched schedule items from API:', scheduleItems);
            if (scheduleItems && scheduleItems.length > 0) {
                const toDate = (value: unknown): Date => {
                    if (typeof value === 'number') {
                        const timestamp = value < 1_000_000_000_000 ? value * 1000 : value;
                        return new Date(timestamp);
                    }
                    if (typeof value === 'string') {
                        const numericValue = Number(value);
                        if (!Number.isNaN(numericValue)) {
                            const timestamp = numericValue < 1_000_000_000_000 ? numericValue * 1000 : numericValue;
                            return new Date(timestamp);
                        }
                    }
                    return new Date(value as string | number | Date);
                };

                scheduleItems.forEach((item: any) => {
                    // console.log('Processing schedule item:', item);
                    const startTime = toDate(item.eventStartTime);
                    this.addScheduleItem({
                        id: item.id,
                        title: item.eventName,
                        dateTime: startTime.toLocaleString('en-US', { month: 'long', day: 'numeric', year: 'numeric', hour: 'numeric', minute: 'numeric', hour12: true }),
                    });
                });
            } else {
                fetchedScheduleItems.forEach(item => this.addScheduleItem(item));
            }
            // Fetch sponsors
            const sponsorsReq = await this.fetchService.customFetch('sponsors');
            const sponsors = (await sponsorsReq.json()).data;
            // console.log('Fetched sponsors from API:', sponsors);
            if (sponsors && sponsors.length > 0) {
                sponsors.forEach((sponsor: any) => {
                    const logoUrl = sponsor.sponsorLogoUrl.startsWith('http') ? sponsor.sponsorLogoUrl : `${location.origin}/${sponsor.sponsorLogoUrl}`;
                    let sponsorLevel = 'meal-tier';
                    switch (sponsor.sponsorLevel) {
                        case 4:
                            sponsorLevel = 'platinum-tier';
                            break;
                        case 3:
                            sponsorLevel = 'gold-tier';
                            break;
                        case 2:
                            sponsorLevel = 'silver-tier';
                            break;
                        case 1:
                            sponsorLevel = 'meal-tier';
                            break;
                    }
                    this.addSponsor({
                        id: sponsor.id,
                        name: sponsor.sponsorName,
                        logoUrl: logoUrl,
                        sponsorLevel: sponsorLevel,
                    })
                });
            } else {
                fetchedSponsors.forEach(sponsor => this.addSponsor(sponsor));
            }
            // Fetch FAQ items
            const faqReq = await this.fetchService.customFetch('faq');
            const faqItems = (await faqReq.json()).data;
            // console.log('Fetched FAQ items from API:', faqItems);
            if (faqItems && faqItems.length > 0) {
                faqItems.forEach((faq: any) => this.addFAQItem({
                    id: faq.id,
                    question: faq.questionText,
                    answer: faq.answerText,
                }));
            } else {
                fetchedFAQItems.forEach(faq => this.addFAQItem(faq));
            }
            // Fetch transportation needs count
            const transportReq = await this.fetchService.customFetch('registrations/transportCount');
            const transportData = (await transportReq.json()).data;
            // console.log('Fetched transport needs count from API:', transportData);
            this._needTransportCount.set(transportData || 0);
        } finally {
            this.isFetching = false;
        }
    }
}

