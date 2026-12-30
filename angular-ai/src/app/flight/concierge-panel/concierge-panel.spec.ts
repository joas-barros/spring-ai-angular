import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Subject } from 'rxjs';
import { ConciergeService } from '../concierge-service';
import { ConciergeEvent, FlightReservation } from '../flight-models';
import { ConciergePanel } from './concierge-panel';

describe('ConciergePanel', () => {
  let fixture: ComponentFixture<ConciergePanel>;
  let events: Subject<ConciergeEvent>;
  const concierge = { chatStream: vi.fn(), decideStream: vi.fn() };

  beforeEach(async () => {
    events = new Subject();
    concierge.chatStream.mockReset().mockImplementation(() => events);
    concierge.decideStream.mockReset().mockImplementation(() => events);
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: ConciergeService, useValue: concierge },
      ],
    });
    fixture = TestBed.createComponent(ConciergePanel);
    fixture.detectChanges();
  });

  const text = () => fixture.nativeElement.textContent as string;

  function button(label: string): HTMLButtonElement | undefined {
    const all = Array.from<HTMLButtonElement>(fixture.nativeElement.querySelectorAll('button'));
    return all.find((b) => b.textContent?.includes(label) || b.ariaLabel === label);
  }

  function send(message: string) {
    fixture.componentInstance['userInput'].set(message);
    fixture.componentInstance.sendMessage();
    fixture.detectChanges();
  }

  /** The server answers and closes the stream; the next request gets a new one. */
  function reply(...list: ConciergeEvent[]) {
    const current = events;
    events = new Subject();
    list.forEach((event) => current.next(event));
    current.complete();
    fixture.detectChanges();
  }

  function askToCancel() {
    send('Cancele a FR-A1B2C3D4');
    reply(
      { type: 'started', conversationId: 'c1' },
      { type: 'confirmation', toCancel: [{ reservationId: 'FR-A1B2C3D4' } as FlightReservation] },
    );
  }

  it('keeps the same conversation between messages', () => {
    send('Oi');
    reply({ type: 'started', conversationId: 'c1' }, { type: 'answer', content: 'Olá' });
    send('E agora?');
    expect(concierge.chatStream.mock.calls[0]).toEqual(['Oi', undefined, undefined]);
    expect(concierge.chatStream.mock.calls[1]).toEqual(['E agora?', 'c1', undefined]);
  });

  it('only decides once, when the button is clicked', () => {
    askToCancel();
    expect(concierge.decideStream).not.toHaveBeenCalled();

    button('Cancel reservation')!.click();
    fixture.detectChanges();
    expect(concierge.decideStream.mock.calls).toEqual([['c1', true]]);
    expect(button('Cancel reservation')).toBeUndefined();
    expect(text()).toContain('You confirmed the cancellation.');
  });

  it('gives up on the request when another message is sent', () => {
    askToCancel();
    send('Deixa pra lá');
    expect(concierge.decideStream).not.toHaveBeenCalled();
    expect(text()).toContain('Not answered.');
    expect(button('Cancel reservation')).toBeUndefined();
  });
});
