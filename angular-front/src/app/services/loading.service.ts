import { computed, Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class LoadingService {
  // Un compteur : plusieurs requetes peuvent etre en cours en meme temps
  private readonly pending = signal(0);
  readonly isLoading = computed(() => this.pending() > 0);

  start() {
    this.pending.update((n) => n + 1);
  }

  stop() {
    this.pending.update((n) => n - 1);
  }
}
