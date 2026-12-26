import { Component, inject } from '@angular/core';
import { MemoryChatService } from '../memory-chat-service';
import { MatCardModule } from '@angular/material/card';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { ChatPanel } from '../chat-panel/chat-panel';


@Component({
  imports: [MatCardModule, MatToolbarModule, MatIconModule, MatListModule, MatSidenavModule, MatButtonModule, ChatPanel],
  selector: 'app-chat-list',
  styleUrl: './chat-list.scss',
  templateUrl: './chat-list.html',
})
export class ChatList {

  readonly memoryChatService = inject(MemoryChatService);
  chats = this.memoryChatService.chatsResource;  // Reactive resource that loads all chats

  /**
   * Selects a chat from the list
   * This triggers the service to load that chat's messages
   */
  selectChat(chatId: string) {
    this.memoryChatService.selectChat(chatId);
  }

  /**
   * Clears the selection to start a new chat
   * When no chat is selected, the panel shows a welcome message
   */
  createNewChat() {
    this.memoryChatService.clearSelection();
  }

  /**
   * Deletes a chat and refreshes the list
   * event.stopPropagation() prevents the chat from being selected when clicking delete
   */
  deleteChat(chatId: string, event: Event) {
    event.stopPropagation();
    this.memoryChatService.deleteChat(chatId).subscribe({
      next: () => {
        if (this.memoryChatService.selectedChatId() === chatId) {
          this.memoryChatService.clearSelection();
        }
        this.chats.reload();
      },
      error: (err) => {
        console.error('Failed to delete chat:', chatId, err);
        this.chats.reload(); // resync the list with the server
      },
    });
  }
}
