import { DatePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { CancelDecision, FlightReservation } from '../flight-models';

@Component({
  imports: [DatePipe, MatButtonModule],
  selector: 'app-cancel-confirmation',
  styleUrl: './cancel-confirmation.scss',
  templateUrl: './cancel-confirmation.html',
})
export class CancelConfirmation {

  readonly reservations = input.required<FlightReservation[]>();
  readonly decision = input.required<CancelDecision>();

  readonly decided = output<boolean>();
}
