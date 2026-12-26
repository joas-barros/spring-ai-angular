import { Component, effect, ElementRef, inject, signal, viewChild } from '@angular/core';
import { MemoryChatService } from '../memory-chat-service';
import { ChatMessage } from '../../chat-message';
import { catchError, of } from 'rxjs';
import { ChatStartResponse } from '../../chat';
import { MatIcon } from '@angular/material/icon';
import { MarkdownToHtmlPipe } from '../../../shared/markdown-to-html-pipe';
import { MatFormField, MatLabel } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { MatFabButton } from '@angular/material/button';
import { FormsModule } from '@angular/forms';

@Component({
  imports: [MatIcon, MarkdownToHtmlPipe, MatFormField, MatLabel, MatInput, MatFabButton, FormsModule],
  selector: 'app-chat-panel',
  styleUrl: './chat-panel.scss',
  templateUrl: './chat-panel.html',
})
export class ChatPanel {

  protected readonly chatHistory = viewChild<ElementRef>('chatHistory');
  protected readonly memoryChatService = inject(MemoryChatService);

  userInput = signal('');
  isLoading = signal(false);
  messages = signal<ChatMessage[]>([]);

  /**
   * Effect: Sync messages from service resource
   *
   * When a user selects a chat from the list, the service loads that chat's messages.
   * This effect automatically updates our local messages signal with the loaded data.
   *
   * Why? Keeps the UI in sync with the service's data without manual subscriptions.
   */
  private readonly syncMessagesEffect = effect(() => {
    const resourceMessages = this.memoryChatService.chatMessagesResource.value();
    if (resourceMessages) {
      this.messages.set(resourceMessages);
    }
  });

  /**
   * Effect: Auto-scroll to bottom when messages change
   *
   * Whenever new messages are added, we want to scroll to show the latest one.
   * setTimeout ensures the DOM has updated before we scroll.
   *
   * Why? Better UX - users always see the newest message without manual scrolling.
   */
  private readonly autoScrollEffect = effect(() => {
    this.messages(); // Read the signal to track changes
    setTimeout(() => this.scrollToBottom(), 0);
  });

  /**
   * Effect: Clear messages when switching chats
   *
   * When the user clicks "New chat" or switches to a different conversation,
   * we clear the current messages to avoid showing the wrong history.
   *
   * Why? Prevents visual glitches where old messages briefly appear.
   */
  private readonly clearMessagesEffect = effect(() => {
    this.memoryChatService.selectedChatId();
    this.messages.set([]);
  });

  /**
   * Sends a user message to the AI
   *
   * Flow:
   * 1. Validates and trims input
   * 2. Adds user message to UI immediately (optimistic update)
   * 3. Sets loading state
   * 4. Calls sendChatMessage() to handle the API request
   */
  sendMessage(): void {
    this.trimUserMessage();
    if (this.userInput() !== '' && !this.isLoading()) {
      this.updateMessages(this.userInput());
      this.isLoading.set(true);
      this.sendChatMessage();
    }
  }

  /**
   * Handles the API call for sending messages
   *
   * Two scenarios:
   * 1. If a chat is selected: Continue existing conversation (POST /api/chat-memory/{chatId})
   * 2. If no chat selected: Start new conversation (POST /api/chat-memory/start)
   *
   * After response: Updates messages and refreshes chat list (for new chats)
   */
  private sendChatMessage() {
    const currentChatId = this.memoryChatService.selectedChatId();
    const message = this.userInput();
    this.userInput.set('');

    if (currentChatId) {
      // Continue existing chat
      this.memoryChatService.continueChat(currentChatId, message)
        .pipe(catchError((error) => this.handleError(error)))
        .subscribe((response: ChatMessage) => {
          if (response) {
            this.updateMessages(response.message, true);
          }
          this.finishMessage();
        });
    } else {
      // Start new chat
      this.memoryChatService.startNewChat(message)
        .pipe(catchError((error) => this.handleError(error)))
        .subscribe((response: ChatStartResponse) => {
          if (response) {
            this.memoryChatService.selectChat(response.chatId);
            this.memoryChatService.chatsResource.reload();  // Refresh sidebar to show new chat
          }
          this.finishMessage();
        });
    }
  }

  /**
   * Handles API errors gracefully
   *
   * Instead of crashing, we show user-friendly error messages based on HTTP status:
   * - 0: Network/connection issues
   * - 404: Chat not found (possibly deleted)
   * - 500: Server error
   * - Default: Generic error message
   *
   * Returns an empty Observable to complete the stream gracefully.
   */
  private handleError(error?: any) {
    console.error('Chat error:', error);

    let errorMessage = 'Sorry, I am unable to process your request at the moment.';

    if (error?.status === 0) {
      errorMessage = 'Unable to connect to the server. Please check your connection.';
    } else if (error?.status === 404) {
      errorMessage = 'Chat not found. Please start a new conversation.';
    } else if (error?.status === 500) {
      errorMessage = 'Server error. Please try again later.';
    }

    this.updateMessages(errorMessage, true);
    this.isLoading.set(false);
    return of();
  }

  /**
   * Cleans up after sending a message
   * Clears the input field and resets loading state
   */
  private finishMessage() {
    this.isLoading.set(false);
  }

  /**
   * Adds a message to the conversation
   * Uses signal.update() for immutable updates - creates new array with added message
   *
   * @param message - The message text
   * @param isBot - Whether the message is from the bot (defaults to false)
   */
  private updateMessages(message: string, isBot: boolean = false): void {
    this.messages.update((messages: ChatMessage[]) => [...messages, { message, isBot }]);
  }

  /**
   * Removes whitespace from user input
   * Prevents sending messages that are only spaces
   */
  private trimUserMessage(): void {
    this.userInput.update((value) => value.trim());
  }

  /**
   * Handles Enter key to send messages
   * Enter alone: Send message
   * Shift+Enter: New line (default textarea behavior)
   */
  onKeyPress(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }


  /**
   * Scrolls the chat container to the bottom
   *
   * Called by the autoScrollEffect whenever messages change.
   * Uses scrollHeight (total content height) to scroll to the very bottom.
   *
   * Why the try/catch? Prevents errors if the component is destroyed
   * while scrolling is in progress.
   */
  private scrollToBottom(): void {
    try {
      const chatElement = this.chatHistory();
      if (chatElement?.nativeElement) {
        chatElement.nativeElement.scrollTop = chatElement.nativeElement.scrollHeight;
      }
    } catch (err) {
      console.error('Failed to scroll chat history:', err);
    }
  }
}
