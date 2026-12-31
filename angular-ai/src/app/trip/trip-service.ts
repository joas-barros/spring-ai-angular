import { inject, Service } from '@angular/core';
import { catchError, endWith, Observable, of, scan, startWith } from 'rxjs';
import { SseClient } from '../shared/sse-client';
import { TripEvent } from './trip-models';
import { applyEvent, EMPTY_PLAN, TripPlan } from './trip-plan';

const CONNECTION_LOST: TripEvent = {
  type: 'error',
  stage: 'details',
  message: 'The connection was lost. Please try again.',
};

@Service()
export class TripService {

  private readonly API = '/api/trip';
  private readonly sseClient = inject(SseClient);

  /**
   * Plan a trip: POST /api/trip/plan/stream
   * Emits the whole plan again each time a part arrives.
   */
  plan(message: string): Observable<TripPlan> {
    return this.sseClient.post<TripEvent>(`${this.API}/plan/stream`, { message }).pipe(
      catchError((err) => {
        console.error('Failed to plan the trip:', err);
        return of(CONNECTION_LOST);
      }),
      endWith<TripEvent>({ type: 'done' }),
      scan(applyEvent, EMPTY_PLAN),
      startWith(EMPTY_PLAN),
    );
  }
}
