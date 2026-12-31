import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { TripFlight } from '../trip-models';

@Component({
  imports: [CurrencyPipe, DatePipe],
  selector: 'app-flight-card',
  styleUrl: './flight-card.scss',
  templateUrl: './flight-card.html',
})
export class FlightCard {
  readonly flight = input.required<TripFlight>();
}
