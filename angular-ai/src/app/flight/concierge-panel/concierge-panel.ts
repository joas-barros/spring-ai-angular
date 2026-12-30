import { afterRenderEffect, Component, computed, DestroyRef, ElementRef, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { finalize, Observable, Subscription } from 'rxjs';
import { MarkdownToHtmlPipe } from '../../shared/markdown-to-html-pipe';
import { CancelConfirmation } from '../cancel-confirmation/cancel-confirmation';
import { ConciergeService } from '../concierge-service';
import { ConciergeEvent, ConciergeMessage } from '../flight-models';
import { ReservationService } from '../reservation-service';

@Component({
  imports: [FormsModule, MatButtonModule, MatIconModule, MatInputModule, MarkdownToHtmlPipe, CancelConfirmation],
  selector: 'app-concierge-panel',
  styleUrl: './concierge-panel.scss',
  templateUrl: './concierge-panel.html',
})
export class ConciergePanel {

  private readonly conciergeService = inject(ConciergeService);
  private readonly reservationService = inject(ReservationService);
  private readonly chatHistory = viewChild<ElementRef<HTMLElement>>('chatHistory');

  private conversationId?: string;
  private answer?: Subscription;

  protected readonly maxLength = 2000; // same limit as ConciergeRequest
  protected readonly selectedId = this.reservationService.selectedReservationId;
  protected readonly userInput = signal('');
  protected readonly messages = signal<ConciergeMessage[]>([]);
  protected readonly isAnswering = computed(() => this.messages().at(-1)?.streaming ?? false);

  constructor() {
    // Cancels the answer in progress when the screen closes
    inject(DestroyRef).onDestroy(() => this.answer?.unsubscribe());

    // Follows the end of the conversation
    afterRenderEffect(() => {
      this.messages();
      const element = this.chatHistory()?.nativeElement;
      if (element) {
        element.scrollTop = element.scrollHeight;
      }
    });
  }

  sendMessage() {
    const message = this.userInput().trim();
    if (!message || this.isAnswering()) {
      return;
    }
    this.userInput.set('');

    // Writing something else instead of deciding leaves the request behind
    if (this.messages().at(-1)?.decision === 'pending') {
      this.updateLast({ decision: 'ignored' });
    }
    this.messages.update((messages) => [...messages, { message, isBot: false }]);
    this.listen(this.conciergeService.chatStream(message, this.conversationId, this.selectedId()));
  }

  decide(approved: boolean) {
    if (!this.conversationId || this.messages().at(-1)?.decision !== 'pending') {
      return;
    }
    this.updateLast({ decision: approved ? 'approved' : 'denied' });
    this.listen(
      this.conciergeService
        .decideStream(this.conversationId, approved)
        // The list shows what the database says, not what the model says
        .pipe(finalize(() => this.reservationService.reservationsResource.reload())),
    );
  }

  stop() {
    this.answer?.unsubscribe();
    this.updateLast({ streaming: false });
  }

  newConversation() {
    this.answer?.unsubscribe();
    this.conversationId = undefined;
    this.messages.set([]);
  }

  onEnter(event: Event) {
    if (!(event as KeyboardEvent).shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }

  private listen(events: Observable<ConciergeEvent>) {
    this.messages.update((messages) => [...messages, { message: '', isBot: true, streaming: true }]);

    this.answer = events.subscribe({
      next: (event) => this.handleEvent(event),
      error: (err) => {
        console.error('Failed to talk to the Concierge:', err);
        this.appendText('\n\nUnable to answer right now. Please try again.');
        this.updateLast({ streaming: false });
      },
      complete: () => this.updateLast({ streaming: false }),
    });
  }

  private handleEvent(event: ConciergeEvent) {
    switch (event.type) {
      case 'started':
        this.conversationId = event.conversationId;
        break;
      case 'answer':
        this.appendText(event.content);
        break;
      case 'confirmation':
        this.updateLast({ toCancel: event.toCancel, decision: 'pending' });
        break;
      case 'error':
        this.appendText('\n\n' + event.content);
        break;
    }
  }

  private appendText(text: string) {
    const last = this.messages().at(-1);
    this.updateLast({ message: (last?.message ?? '') + text });
  }

  private updateLast(change: Partial<ConciergeMessage>) {
    this.messages.update((messages) =>
      messages.map((message, i) => (i === messages.length - 1 ? { ...message, ...change } : message)),
    );
  }
}
