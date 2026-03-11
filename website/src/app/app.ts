import { Component, OnDestroy, OnInit, PLATFORM_ID, inject } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { Router, NavigationEnd, RouterOutlet } from '@angular/router';
import { Subscription } from 'rxjs';
import { filter } from 'rxjs/operators';
import { HeaderComponent } from './core/components/header.component';
import { FooterComponent } from './core/components/footer.component';
import { BackgroundComponent } from "./core/components/background.component";
import { NotificationComponent } from './core/components/notification.component';
import { SiteNotificationBannerComponent } from './core/components/site-notification-banner.component';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, HeaderComponent, FooterComponent, BackgroundComponent, NotificationComponent, SiteNotificationBannerComponent],
  templateUrl: './app.html'
})
export class App implements OnInit, OnDestroy {
  protected readonly platformId = inject(PLATFORM_ID);
  protected readonly router = inject(Router);
  private routeSub?: Subscription;
  ngOnInit(): void {
    const isBrowser = isPlatformBrowser(this.platformId);
    if (isBrowser) {
      window.scrollTo(0, 0); // Scroll to top on component init
      this.routeSub = this.router.events
        .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
        .subscribe(() => {
          window.scrollTo(0, 0);
        });
    }
  }

  ngOnDestroy(): void {
    if (this.routeSub) {
      this.routeSub.unsubscribe();
    }
  }
}
