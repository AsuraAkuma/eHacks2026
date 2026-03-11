import { Component } from "@angular/core";

@Component({
    selector: 'app-loader',
    template: `
        <div class="loader-backdrop" id="loaderBackdrop">
            <div class="loader-spinner"></div>
        </div>
    `,
    styleUrls: ['../../CSS/loader.component.css', '../../CSS/base.css']
})
export class LoaderComponent {

}