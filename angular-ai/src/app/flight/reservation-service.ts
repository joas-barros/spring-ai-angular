import { httpResource } from '@angular/common/http';
import { Service, signal } from '@angular/core';
import { FlightReservation } from './flight-models';

@Service()
export class ReservationService {

  readonly selectedReservationId = signal<string | undefined>(undefined);

  /**
   * List reservations: GET /api/flight-reservations
   */
  readonly reservationsResource = httpResource<FlightReservation[]>(() => '/api/flight-reservations');
}
