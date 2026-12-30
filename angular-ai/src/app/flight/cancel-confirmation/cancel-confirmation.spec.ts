import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FlightReservation } from '../flight-models';
import { CancelConfirmation } from './cancel-confirmation';

const RESERVATION: FlightReservation = {
  reservationId: 'FR-A1B2C3D4',
  flightNumber: 'SF101',
  passengerName: 'Maria Souza',
  passengerEmail: 'maria@example.com',
  departureAirport: 'FOR',
  arrivalAirport: 'GRU',
  departureAt: '2030-01-15T10:30:00',
  seatNumber: '12A',
  flightClass: 'ECONOMY',
  status: 'CONFIRMED',
};

describe('CancelConfirmation', () => {
  let fixture: ComponentFixture<CancelConfirmation>;
  let decisions: boolean[];

  beforeEach(async () => {
    fixture = TestBed.createComponent(CancelConfirmation);
    fixture.componentRef.setInput('reservations', [RESERVATION]);
    fixture.componentRef.setInput('decision', 'pending');
    decisions = [];
    fixture.componentInstance.decided.subscribe((approved) => decisions.push(approved));
    await fixture.whenStable();
  });

  const buttons = () => Array.from<HTMLButtonElement>(fixture.nativeElement.querySelectorAll('button'));

  it('shows which reservation will be cancelled and emits the decision', () => {
    expect(fixture.nativeElement.textContent).toContain('FR-A1B2C3D4');
    expect(fixture.nativeElement.textContent).toContain('Maria Souza');

    buttons().forEach((button) => button.click());
    expect(decisions).toEqual([false, true]);
  });

  it('does not offer to cancel a reservation that does not exist', async () => {
    fixture.componentRef.setInput('reservations', []);
    await fixture.whenStable();
    expect(buttons().map((button) => button.textContent?.trim())).toEqual(['Keep']);
  });

  it('has no buttons after the decision', async () => {
    fixture.componentRef.setInput('decision', 'approved');
    await fixture.whenStable();
    expect(buttons()).toEqual([]);
  });

  const warning = () => fixture.nativeElement.querySelector('.warning');

  it('warns when the reservation is not the one open on screen', async () => {
    fixture.componentRef.setInput('selectedId', 'FR-OTHER000');
    await fixture.whenStable();
    expect(warning()?.textContent).toContain('FR-OTHER000');
  });

  it('does not warn when the reservation is the one open on screen, or nothing is open', async () => {
    expect(warning()).toBeNull();
    fixture.componentRef.setInput('selectedId', 'FR-A1B2C3D4');
    await fixture.whenStable();
    expect(warning()).toBeNull();
  });

  it('stops warning after the decision', async () => {
    fixture.componentRef.setInput('selectedId', 'FR-OTHER000');
    fixture.componentRef.setInput('decision', 'denied');
    await fixture.whenStable();
    expect(warning()).toBeNull();
  });
});
