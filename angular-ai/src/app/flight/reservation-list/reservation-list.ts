import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { FlightReservation } from '../flight-models';
import { ReservationService } from '../reservation-service';

@Component({
  imports: [DatePipe, MatButtonModule, MatIconModule, MatListModule],
  selector: 'app-reservation-list',
  styleUrl: './reservation-list.scss',
  templateUrl: './reservation-list.html',
})
export class ReservationList {

  private readonly reservationService = inject(ReservationService);

  protected readonly reservations = this.reservationService.reservationsResource;
  protected readonly selectedId = this.reservationService.selectedReservationId;

  // A second click on the same reservation clears the selection
  toggle(reservation: FlightReservation) {
    this.selectedId.update((id) => (id === reservation.reservationId ? undefined : reservation.reservationId));
  }
}
