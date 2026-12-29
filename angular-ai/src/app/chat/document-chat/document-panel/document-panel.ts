import { afterRenderEffect, Component, computed, effect, ElementRef, inject, linkedSignal, signal, viewChild } from '@angular/core';
import { Subscription } from 'rxjs';
import { RagService } from '../rag-service';
import { DocumentChatMessage, RagStreamEvent } from '../rag-models';
import { MarkdownToHtmlPipe } from '../../../shared/markdown-to-html-pipe';
import { MatFormField, MatInput, MatLabel } from '@angular/material/input';
import { MatIcon } from '@angular/material/icon';
import { MatFabButton } from '@angular/material/button';
import { FormsModule } from '@angular/forms';
import { DecimalPipe } from '@angular/common';

@Component({
  imports: [
    DecimalPipe, FormsModule, MatFabButton, MatFormField, MatLabel, MatIcon, MatInput, MarkdownToHtmlPipe
  ],
  selector: 'app-document-panel',
  styleUrl: './document-panel.scss',
  templateUrl: './document-panel.html',
})
export class DocumentPanel {

  private readonly ragService = inject(RagService);
  private readonly chatHistory = viewChild<ElementRef<HTMLElement>>('chatHistory');
  private answer?: Subscription;

  protected readonly document = this.ragService.selectedDocument;
  protected readonly userInput = signal('');

  // Starts empty again whenever the selected document changes
  protected readonly messages = linkedSignal<string | undefined, DocumentChatMessage[]>({
    source: this.ragService.selectedDocumentId,
    computation: () => [],
  });

  protected readonly isAnswering = computed(() => this.messages().at(-1)?.streaming ?? false);

  constructor() {
    // Cancels the answer in progress when the document changes or the screen closes
    effect((onCleanup) => {
      this.ragService.selectedDocumentId();
      onCleanup(() => this.answer?.unsubscribe());
    });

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
    const question = this.userInput().trim();
    const document = this.document();
    if (!question || !document || this.isAnswering()) {
      return;
    }

    this.userInput.set('');
    this.messages.update((messages) => [
      ...messages,
      { message: question, isBot: false },
      { message: '', isBot: true, streaming: true },
    ]);

    this.answer = this.ragService.askStream(question, document.id).subscribe({
      next: (event) => this.handleEvent(event),
      error: (err) => {
        console.error('Failed to ask about the document:', err);
        this.appendText('\n\nUnable to answer right now. Please try again.');
        this.updateLast({ streaming: false });
      },
      complete: () => this.updateLast({ streaming: false }),
    });
  }

  stop() {
    this.answer?.unsubscribe();
    this.updateLast({ streaming: false });
  }

  onEnter(event: Event) {
    if (!(event as KeyboardEvent).shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }

  private handleEvent(event: RagStreamEvent) {
    switch (event.type) {
      case 'answer':
        this.appendText(event.content);
        break;
      case 'sources':
        this.updateLast({ sources: event.sources });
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

  private updateLast(change: Partial<DocumentChatMessage>) {
    this.messages.update((messages) =>
      messages.map((message, i) => (i === messages.length - 1 ? { ...message, ...change } : message)),
    );
  }

}
