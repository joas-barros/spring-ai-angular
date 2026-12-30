import { DatePipe } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';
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
  readonly selectedId = input<string>();

  readonly decided = output<boolean>();

  // The model follows the code the passenger typed, which may not be the reservation open on screen
  protected readonly notSelected = computed(() => {
    const selectedId = this.selectedId();
    return !!selectedId && this.reservations().some((reservation) => reservation.reservationId !== selectedId);
  });
}
