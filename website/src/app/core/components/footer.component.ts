import { Component, inject } from "@angular/core";
import { RouterLink } from "@angular/router";
import { EventDetailsService } from "../services/eventDetails.service";

@Component({
    standalone: true,
    imports: [RouterLink],
    selector: 'app-footer',
    template: `
            <footer class="footer">
        <div class="footer-content">
            <div class="footer-section">
                <h4>Quick Links</h4>
                <a href="#details">Event Details</a>
                <a href="#schedule">Schedule</a>
                <a href="#sponsors">Sponsors</a>
                <a href="#faq">FAQ</a>
            </div>
            <div class="footer-section">
                <h4>Resources</h4>
                <a [routerLink]="['/register']">Register</a>
                <a [routerLink]="['/login']">Login</a>
                <a [routerLink]="['/teams']">View Teams</a>
            </div>
            <div class="footer-section">
                <h4>Contact Us</h4>
                <p>{{eventDetails.eventHost()}}<br></p>
                <a href="mailto:siue.ehacks@gmail.com">Email: siue.ehacks@gmail.com</a>
            </div>
            <!-- <div class="footer-section">
                <h4>Follow Us</h4>
                <div class="footer-social">
                    <a href="#" class="social-link">f</a>
                    <a href="#" class="social-link">𝕏</a>
                    <a href="#" class="social-link">in</a>
                    <a href="#" class="social-link">ig</a>
                </div>
            </div> -->
        </div>
        <div class="footer-bottom">
            <p>&copy; 2026 eHacks. All rights reserved. </p>
        </div>
    </footer>
    `,
    styleUrls: ['../../CSS/footer.component.css', '../../CSS/base.css']
})
export class FooterComponent {
    // Component logic can be added here if needed
    eventDetails = inject(EventDetailsService)
}