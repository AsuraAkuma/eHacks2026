import { Component, Input } from "@angular/core";

@Component({
    selector: 'schedule-timeline-item',
    template: `
        <div class="timeline-item" id="timeline-item-{{id}}">
            <div class="timeline-marker"></div>
            <div class="timeline-content">
                <h4>{{title}}</h4>
                <p>{{dateTime}}</p>
            </div>
        </div>
    `,
    styleUrls: ['../../CSS/scheduletimelineItem.css', '../../CSS/base.css']
})
export class ScheduleTimelineItemComponent {
    @Input() title: string = '';
    @Input() dateTime: string = '';
    @Input() id: number | string = '';
}