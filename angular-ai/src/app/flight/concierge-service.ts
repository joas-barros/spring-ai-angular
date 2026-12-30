import { inject, Service } from '@angular/core';
import { SseClient } from '../shared/sse-client';
import { ConciergeEvent } from './flight-models';

@Service()
export class ConciergeService {

  private readonly API = '/api/concierge';
  private readonly sseClient = inject(SseClient);

  /**
   * Send a message: POST /api/concierge/stream
   */
  chatStream(message: string, conversationId?: string, reservationId?: string) {
    return this.sseClient.post<ConciergeEvent>(`${this.API}/stream`, {
      message,
      conversationId,
      reservationId,
    });
  }

  /**
   * Answer a pending cancellation: POST /api/concierge/{conversationId}/decision/stream
   */
  decideStream(conversationId: string, approved: boolean) {
    return this.sseClient.post<ConciergeEvent>(`${this.API}/${conversationId}/decision/stream`, { approved });
  }
}
