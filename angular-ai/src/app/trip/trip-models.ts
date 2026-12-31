import { Source } from '../chat/document-chat/rag-models';

export interface TripDetails {
  origin: string;
  destination: string;
  startDate: string;
  endDate: string;
  travelers: number;
  budget: number | null;
  currency: string;
  interests: string;
}

export interface TripFlight {
  airline: string;
  flightNumber: string;
  origin: string;
  destination: string;
  departureDate: string;
  returnDate: string;
  pricePerPerson: number;
  totalPrice: number;
  currency: string;
}

export interface DailyForecast {
  date: string;
  minC: number;
  maxC: number;
  condition: string;
}

export interface DayPlan {
  date: string;
  forecast: DailyForecast | null;
  activities: string;
}

export interface Itinerary {
  climate: string;
  days: DayPlan[];
}

export interface Budget {
  currency: string;
  flight: number | null;
  lodging: number;
  food: number;
  activities: number;
  total: number;
  remaining: number | null;
  tip: string;
}

export interface TravelDocs {
  answer: string;
  sources: Source[];
}

export type TripStage = 'details' | 'flight' | 'itinerary' | 'budget' | 'docs';

export type TripEvent =
  | { type: 'details'; details: TripDetails }
  | { type: 'flight'; flight: TripFlight }
  | { type: 'itinerary'; itinerary: Itinerary }
  | { type: 'budget'; budget: Budget }
  | { type: 'docs'; docs: TravelDocs }
  | { type: 'error'; stage: TripStage; message: string }
  | { type: 'done' };
