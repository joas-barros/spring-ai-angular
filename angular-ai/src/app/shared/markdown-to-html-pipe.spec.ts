import { TestBed } from '@angular/core/testing';
import { MarkdownToHtmlPipe } from './markdown-to-html-pipe';

describe('MarkdownToHtmlPipe', () => {
  let pipe: MarkdownToHtmlPipe;

  beforeEach(() => {
    pipe = TestBed.runInInjectionContext(() => new MarkdownToHtmlPipe());
  });

  /** Renders the result like [innerHTML] does and returns the element. */
  function render(markdown: string): HTMLElement {
    const element = document.createElement('div');
    element.innerHTML = pipe.transform(markdown);
    return element;
  }

  it('still formats bold and lists', () => {
    const element = render('**oi**\n\n- um\n- dois');
    expect(element.querySelector('strong')?.textContent).toBe('oi');
    expect(element.querySelectorAll('li').length).toBe(2);
  });

  it.each([
    ['markdown image', '![foto](https://evil.example/?email=maria)'],
    ['image inside a link', '[![foto](https://evil.example/a.png)](https://evil.example)'],
    ['reference image', '![foto][x]\n\n[x]: https://evil.example/a.png'],
    ['HTML image in a paragraph', 'oi <img src="https://evil.example/a.png">'],
    ['HTML block', '<div><img src="https://evil.example/a.png"></div>'],
  ])('does not create an image from a %s', (_, markdown) => {
    expect(render(markdown).querySelector('img, video, audio, source, picture')).toBeNull();
  });

  it('shows the address of a link, without making it clickable', () => {
    const element = render('[Clique aqui](https://evil.example/login)');
    expect(element.querySelector('a')).toBeNull();
    expect(element.textContent?.trim()).toBe('Clique aqui (https://evil.example/login)');
  });

  it('does not repeat an address that is already the text', () => {
    expect(render('https://example.com/a?b=1&c=2').textContent?.trim()).toBe('https://example.com/a?b=1&c=2');
  });

  it('returns an empty string without a value', () => {
    expect(pipe.transform(null)).toBe('');
  });
});
