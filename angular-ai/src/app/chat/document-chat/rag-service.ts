import { computed, inject, Service, signal } from '@angular/core';
import { SseClient } from '../../shared/sse-client';
import { HttpClient, httpResource } from '@angular/common/http';
import { DocumentMetadata, RagStreamEvent } from './rag-models';

@Service()
export class RagService {

  private readonly API = '/api/rag';
  private readonly http = inject(HttpClient);
  private readonly sseClient = inject(SseClient);

  readonly selectedDocumentId = signal<string | undefined>(undefined);

  /**
   * List documents: GET /api/rag/documents
   */
  readonly documentsResource = httpResource<DocumentMetadata[]>(() => `${this.API}/documents`);

  readonly selectedDocument = computed(() =>
    this.documentsResource.hasValue()
      ? this.documentsResource.value().find((doc) => doc.id === this.selectedDocumentId())
      : undefined,
  );

  /**
   * Upload a PDF: POST /api/rag/upload
   */
  uploadDocument(file: File) {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<DocumentMetadata>(`${this.API}/upload`, formData);
  }

  /**
   * Delete a document and its chunks: DELETE /api/rag/documents/{id}
   */
  deleteDocument(id: string) {
    return this.http.delete<void>(`${this.API}/documents/${id}`);
  }

  /**
   * Ask about one document: POST /api/rag/ask/stream
   */
  askStream(question: string, documentId: string) {
    return this.sseClient.post<RagStreamEvent>(`${this.API}/ask/stream`, { question, documentId });
  }
}
