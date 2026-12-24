import { Component, ElementRef, inject, signal, ViewChild } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatToolbar } from '@angular/material/toolbar';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { FormsModule } from '@angular/forms';
import { NgClass } from '@angular/common';
import { ChatService } from '../chat-service';
import { MarkdownPipe } from '../markdown-pipe';

@Component({
  imports: [MatCardModule, MatToolbar, MatInputModule, MatButtonModule, MatIconModule, FormsModule, NgClass, MarkdownPipe],
  selector: 'app-simple-chat',
  styleUrl: './simple-chat.scss',
  templateUrl: './simple-chat.html',
})
export class SimpleChat {

  @ViewChild('chatHistory')
  private chatHistory!: ElementRef;

  private chatService = inject(ChatService);

  userInput = '';
  isLoading = false;

  local = false;

  messages = signal([
    {text: "Hello! How can I assist you today?", isBot: true},
  ]);

  sendMessage(): void {
    this.trimUserMessage();
    if (this.userInput !== '' && !this.isLoading) {
      this.updateMessages(this.userInput);
      this.isLoading = true;
      if (this.local) {
        this.simulateResponse();
      } else {
        this.sendChatMessage();
      }
      this.userInput = '';
    }
  }

  private sendChatMessage() {
    this.chatService.sendChatMessage(this.userInput).subscribe({
      next: (response) => {
        this.updateMessages(response.message, response.isBot);
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error sending chat message:', error);
        this.updateMessages('Error sending message. Please try again.', true);
        this.isLoading = false;
      }
    });
  }

  private updateMessages(text: string, isBot = false): void {
    this.messages.update(messages => [...messages, {text: text, isBot: isBot}]);
    this.scrollToBottom();
  }

  private trimUserMessage(): void {
    this.userInput = this.userInput.trim();
  }

  private simulateResponse(): void {
    setTimeout(() => {
      const response = "This is a simulated response from the bot.";
      this.updateMessages(response, true);
      this.isLoading = false;
    }, 2000);
  }

  private scrollToBottom(): void {
    try {
      this.chatHistory.nativeElement.scrollTop = this.chatHistory.nativeElement.scrollHeight;
    } catch (err) {

    }
  }
}
