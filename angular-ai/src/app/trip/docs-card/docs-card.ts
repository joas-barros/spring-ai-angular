import { Component, input } from '@angular/core';
import { MarkdownToHtmlPipe } from '../../shared/markdown-to-html-pipe';
import { TravelDocs } from '../trip-models';

@Component({
  imports: [MarkdownToHtmlPipe],
  selector: 'app-docs-card',
  styleUrl: './docs-card.scss',
  templateUrl: './docs-card.html',
})
export class DocsCard {
  readonly docs = input.required<TravelDocs>();
}
