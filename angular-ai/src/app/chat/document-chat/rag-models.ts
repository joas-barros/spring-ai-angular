import { ChatMessage } from '../chat-message';

export type DocumentStatus = 'PROCESSING' | 'READY' | 'ERROR';

export interface DocumentMetadata {
  id: string;
  filename: string;
  fileSize: number;
  status: DocumentStatus;
  errorMessage: string | null;
  uploadDate: string;
}

export interface Source {
  filename: string;
  page: number | null;
  score: number;
  snippet: string;
}

export type RagStreamEvent =
  | { type: 'answer'; content: string }
  | { type: 'sources'; sources: Source[] }
  | { type: 'error'; content: string };

export interface DocumentChatMessage extends ChatMessage {
  sources?: Source[];
  streaming?: boolean;
}
