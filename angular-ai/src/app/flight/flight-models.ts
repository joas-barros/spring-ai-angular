import { ChatMessage } from '../chat/chat-message';

export type FlightClass = 'ECONOMY' | 'PREMIUM_ECONOMY' | 'BUSINESS';

export type ReservationStatus = 'PENDING' | 'CONFIRMED' | 'CHECKED_IN' | 'COMPLETED' | 'CANCELLED';

export interface FlightReservation {
  reservationId: string;
  flightNumber: string;
  passengerName: string;
  passengerEmail: string;
  departureAirport: string;
  arrivalAirport: string;
  departureAt: string;
  seatNumber: string | null;
  flightClass: FlightClass;
  status: ReservationStatus;
}

export type ConciergeEvent =
  | { type: 'started'; conversationId: string }
  | { type: 'answer'; content: string }
  | { type: 'confirmation'; toCancel: FlightReservation[] }
  | { type: 'error'; content: string };

export type CancelDecision = 'pending' | 'approved' | 'denied' | 'ignored';

export interface ConciergeMessage extends ChatMessage {
  streaming?: boolean;
  toCancel?: FlightReservation[];
  decision?: CancelDecision;
}
