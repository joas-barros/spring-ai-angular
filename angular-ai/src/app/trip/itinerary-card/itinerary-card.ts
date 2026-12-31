import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { Itinerary } from '../trip-models';

@Component({
  imports: [DatePipe],
  selector: 'app-itinerary-card',
  styleUrl: './itinerary-card.scss',
  templateUrl: './itinerary-card.html',
})
export class ItineraryCard {
  readonly itinerary = input.required<Itinerary>();
}
