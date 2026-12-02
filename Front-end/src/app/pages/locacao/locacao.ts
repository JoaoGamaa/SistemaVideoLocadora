import { CurrencyPipe, DatePipe } from '@angular/common';
import { afterNextRender, Component, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { finalize, forkJoin } from 'rxjs';
import {
  CadastroApiService,
  ClienteRegistro,
  ItemRegistro,
  LocacaoRegistro,
  mensagemDaApi,
} from '../../shared/cadastro-api.service';

@Component({
  selector: 'app-locacao',
  imports: [FormsModule, DatePipe, CurrencyPipe],
  templateUrl: './locacao.html',
  styleUrl: './locacao.css',
})
export class Locacao {
  readonly clientes = signal<ClienteRegistro[]>([]);
  readonly itens = signal<ItemRegistro[]>([]);
  readonly locacoes = signal<LocacaoRegistro[]>([]);

  clienteId: number | null = null;
  itemId: number | null = null;
  mensagem = '';
  erro = '';
  carregando = true;
  processando = false;

  constructor(private readonly api: CadastroApiService) {
    afterNextRender(() => this.recarregar());
  }

  get clientesAtivos(): ClienteRegistro[] {
    return this.clientes().filter(
      (cliente) => cliente.ativo && (cliente.titular === null || cliente.titular.ativo),
    );
  }

  get itensDisponiveis(): ItemRegistro[] {
    return this.itens().filter((item) => item.disponivel);
  }

  get locacoesRecentes(): LocacaoRegistro[] {
    return this.locacoes().slice(0, 15);
  }

  locar(formulario: NgForm): void {
    this.limparFeedback();
    if (this.clienteId === null) {
      this.erro = 'Selecione o cliente.';
      return;
    }
    if (this.itemId === null) {
      this.erro = 'Selecione o item a ser locado.';
      return;
    }

    this.processando = true;
    this.api.locarItem(this.clienteId, this.itemId).pipe(finalize(() => (this.processando = false))).subscribe({
      next: (locacao) => {
        this.locacoes.update((lista) => [locacao, ...lista]);
        this.itens.update((lista) =>
          lista.map((item) => (item.id === locacao.item.id ? { ...item, disponivel: false } : item)),
        );
        this.mensagem = `Locação registrada. Devolver até ${this.formatarData(locacao.dataDevolucaoPrevista)}.`;
        this.clienteId = null;
        this.itemId = null;
        formulario.resetForm({ clienteId: null, itemId: null });
      },
      error: (erro) => {
        this.erro = mensagemDaApi(erro, 'Não foi possível registrar a locação. Tente novamente.');
      },
    });
  }

  recarregar(): void {
    this.limparFeedback();
    this.carregando = true;
    forkJoin({
      clientes: this.api.listarClientes(),
      itens: this.api.listarItens(),
      locacoes: this.api.listarLocacoes(),
    }).pipe(finalize(() => (this.carregando = false))).subscribe({
      next: ({ clientes, itens, locacoes }) => {
        this.clientes.set(clientes);
        this.itens.set(itens);
        this.locacoes.set(locacoes);
      },
      error: (erro) => {
        this.erro = mensagemDaApi(
          erro,
          'Não foi possível carregar os dados. Confirme se o backend está em execução.',
        );
      },
    });
  }

  private formatarData(data: string): string {
    const [ano, mes, dia] = data.split('-');
    return `${dia}/${mes}/${ano}`;
  }

  private limparFeedback(): void {
    this.mensagem = '';
    this.erro = '';
  }
}
