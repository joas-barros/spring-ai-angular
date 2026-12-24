import { MarkdownPipe } from './markdown-pipe';

describe('MarkdownPipe', () => {
  const pipe = new MarkdownPipe();

  it('converts bold and lists to HTML', () => {
    const html = pipe.transform('**oi**\n\n- um\n- dois');
    expect(html).toContain('<strong>oi</strong>');
    expect(html).toContain('<li>um</li>');
  });

  it('renders fenced code blocks', () => {
    const html = pipe.transform('```ts\nconst x = 1;\n```');
    expect(html).toContain('<pre><code class="language-ts">');
  });

  it('turns single line breaks into <br>', () => {
    expect(pipe.transform('a\nb')).toContain('<br>');
  });

  it('returns an empty string for null or undefined', () => {
    expect(pipe.transform(null)).toBe('');
    expect(pipe.transform(undefined)).toBe('');
  });
});
