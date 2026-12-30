import { inject, Pipe, PipeTransform, SecurityContext } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { Marked } from 'marked';

const markdown = new Marked({
  renderer: {
    image: ({ text }) => escapeHtml(text),

    link({ href, tokens }) {
      const text = this.parser.parseInline(tokens);
      const address = escapeHtml(href);
      return text === address ? address : `${text} (${address})`;
    },

    html: ({ text }) => escapeHtml(text),
  },
});

function escapeHtml(text: string): string {
  return text
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;');
}

@Pipe({
  name: 'markdownToHtml',
})
export class MarkdownToHtmlPipe implements PipeTransform {
  private readonly sanitizer = inject(DomSanitizer);

  transform(value: string | null | undefined): string {
    const html = markdown.parse(value ?? '', { async: false });
    return this.sanitizer.sanitize(SecurityContext.HTML, html) ?? '';
  }
}
