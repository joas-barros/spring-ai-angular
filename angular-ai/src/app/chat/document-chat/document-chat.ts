import { Component, inject, signal } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { RagService } from './rag-service';
import { DocumentMetadata } from './rag-models';
import { finalize } from 'rxjs';
import { MatCardModule } from '@angular/material/card';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatButtonModule } from '@angular/material/button';
import { DocumentPanel } from './document-panel/document-panel';

const MAX_FILE_SIZE = 10 * 1024 * 1024; // same limit as application.yaml

@Component({
  imports: [MatCardModule, MatToolbarModule, MatIconModule, MatListModule, MatSidenavModule, MatButtonModule, DocumentPanel],
  selector: 'app-document-chat',
  styleUrl: './document-chat.scss',
  templateUrl: './document-chat.html',
})
export class DocumentChat {

  private readonly snackBar = inject(MatSnackBar);
  protected readonly ragService = inject(RagService);

  protected readonly documents = this.ragService.documentsResource;
  protected readonly isUploading = signal(false);

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = ''; // lets the user pick the same file again

    if (!file) {
      return;
    }
    if (file.type !== 'application/pdf') {
      this.notify('Please select a PDF file.');
      return;
    }
    if (file.size > MAX_FILE_SIZE) {
      this.notify('The PDF must be 10 MB or smaller.');
      return;
    }
    this.upload(file);
  }

  selectDocument(doc: DocumentMetadata) {
    if (doc.status === 'READY') {
      this.ragService.selectedDocumentId.set(doc.id);
    }
  }

  deleteDocument(doc: DocumentMetadata, event: Event) {
    event.stopPropagation(); // the click must not select the document
    if (!confirm(`Delete "${doc.filename}"?`)) {
      return;
    }
    this.ragService.deleteDocument(doc.id).subscribe({
      next: () => {
        if (this.ragService.selectedDocumentId() === doc.id) {
          this.ragService.selectedDocumentId.set(undefined);
        }
        this.documents.reload();
      },
      error: (err) => {
        console.error('Failed to delete document:', doc.id, err);
        this.notify('Could not delete the document.');
        this.documents.reload(); // resync the list with the server
      },
    });
  }

  private upload(file: File) {
    this.isUploading.set(true);
    this.ragService
      .uploadDocument(file)
      .pipe(finalize(() => this.isUploading.set(false)))
      .subscribe({
        next: (doc) => {
          this.documents.reload();
          if (doc.status === 'READY') {
            this.ragService.selectedDocumentId.set(doc.id);
          } else {
            this.notify(doc.errorMessage ?? 'Could not process the PDF.');
          }
        },
        error: (err) => {
          console.error('Failed to upload document:', err);
          this.notify('Upload failed. Please try again.');
        },
      });
  }

  private notify(message: string) {
    this.snackBar.open(message, 'Close', { duration: 6000 });
  }
}
