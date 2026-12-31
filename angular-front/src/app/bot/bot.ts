import { HttpClient, HttpDownloadProgressEvent, HttpEventType } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { MarkdownComponent } from 'ngx-markdown';
import { GATEWAY_URL } from '../api';

interface Message {
  from: 'user' | 'bot';
  content: string;
  error?: boolean;
}

@Component({
  selector: 'app-bot',
  imports: [FormsModule, MarkdownComponent],
  templateUrl: './bot.html',
  styleUrl: './bot.css',
})
export class Bot {
  private readonly http = inject(HttpClient);
  private readonly destroyRef = inject(DestroyRef);
  // Une conversation (donc une memoire cote agent) par ouverture de la page
  private readonly conversationId = crypto.randomUUID();

  protected query = '';
  protected readonly messages = signal<Message[]>([]);
  protected readonly waiting = signal(false);

  askAgentStream() {
    const query = this.query.trim();
    if (!query || this.waiting()) {
      return;
    }
    this.query = '';
    this.waiting.set(true);
    this.messages.update((list) => [...list, { from: 'user', content: query }, { from: 'bot', content: '' }]);

    this.http
      .get(`${GATEWAY_URL}/EBANK-BOT/chatStream`, {
        params: { query, conversationId: this.conversationId },
        responseType: 'text',
        observe: 'events',
        reportProgress: true,
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (event) => {
          if (event.type === HttpEventType.DownloadProgress) {
            // partialText contient tout le texte recu depuis le debut
            this.updateAnswer({ content: (event as HttpDownloadProgressEvent).partialText ?? '' });
          } else if (event.type === HttpEventType.Response) {
            this.updateAnswer({ content: event.body ?? '' });
          }
        },
        error: () => {
          this.updateAnswer({ content: 'Le chatbot est indisponible.', error: true });
          this.waiting.set(false);
        },
        complete: () => this.waiting.set(false),
      });
  }

  private updateAnswer(change: Partial<Message>) {
    this.messages.update((list) => [...list.slice(0, -1), { ...list[list.length - 1], ...change }]);
  }
}
