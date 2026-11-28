import { Component, afterNextRender, computed, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

// A API devolve cada produto; aceitamos categoria como texto ou como objeto.
interface Produto {
  id: number;
  nome: string;
  descricao?: string;
  preco: number;
  categoria?: any;
  categoriaId?: number;
  categoriaNome?: string;
}

const API = '/api/produtos';

@Component({
  selector: 'app-root',
  imports: [FormsModule, CurrencyPipe],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private http = inject(HttpClient);

  produtos = signal<Produto[]>([]);
  carregando = signal(true);
  erro = signal('');
  filtro = signal('Todas');
  mensagem = signal('');

  novo = { nome: '', descricao: '', preco: 0, categoriaId: 1 };

  categorias = computed(() => {
    const nomes = new Set(this.produtos().map(p => this.nomeCategoria(p)));
    return ['Todas', ...Array.from(nomes).filter(n => n)];
  });

  visiveis = computed(() =>
    this.produtos().filter(p => this.filtro() === 'Todas' || this.nomeCategoria(p) === this.filtro())
  );

  constructor() {
    // só no navegador (evita chamar a API durante a renderização no servidor)
    afterNextRender(() => this.carregar());
  }

  nomeCategoria(p: Produto): string {
    if (p.categoriaNome) return p.categoriaNome;
    if (typeof p.categoria === 'string') return p.categoria;
    if (p.categoria && p.categoria.nome) return p.categoria.nome;
    return '';
  }

  carregar() {
    this.carregando.set(true);
    this.erro.set('');
    this.http.get<Produto[]>(API).subscribe({
      next: lista => { this.produtos.set(lista); this.carregando.set(false); },
      error: () => {
        this.erro.set('Não consegui falar com a API. Confira se o servidor Spring Boot está rodando na porta 8080.');
        this.carregando.set(false);
      }
    });
  }

  criar() {
    this.mensagem.set('');
    this.http.post<Produto>(API, this.novo).subscribe({
      next: () => {
        this.mensagem.set('Produto criado!');
        this.novo = { nome: '', descricao: '', preco: 0, categoriaId: this.novo.categoriaId };
        this.carregar();
      },
      error: e => this.mensagem.set('Erro: ' + (e.error?.mensagem || e.error?.message || e.error?.erro || 'dados inválidos'))
    });
  }

  apagar(p: Produto) {
    if (!confirm('Apagar "' + p.nome + '"?')) return;
    this.http.delete(API + '/' + p.id).subscribe({
      next: () => this.carregar(),
      error: () => this.mensagem.set('Não foi possível apagar.')
    });
  }
}
