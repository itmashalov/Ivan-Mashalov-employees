import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';

interface PairProjectDays { emp1:number; emp2:number; projectId:number; days:number; }
interface TopPairResponse { emp1:number; emp2:number; totalDays:number; details: PairProjectDays[]; }

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  uploading = signal(false);
  error = signal<string | null>(null);
  result = signal<TopPairResponse | null>(null);

  constructor(private http: HttpClient) {}

  onFileSelected(ev: Event) {
    const input = ev.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;
    const file = input.files[0];
    const form = new FormData();
    form.append('file', file);
    this.uploading.set(true);
    this.error.set(null);
    this.result.set(null);
    this.http.post<TopPairResponse>('http://localhost:8080/api/upload', form)
      .subscribe({
        next: (res) => { this.result.set(res); this.uploading.set(false); },
        error: (err) => { this.error.set(err?.error?.message || 'Upload failed'); this.uploading.set(false); }
      });
  }
}
