import { DatePipe } from '@angular/common';
import { afterNextRender, Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { CadastroApiService, LocacaoRegistro, mensagemDaApi } from '../../shared/cadastro-api.service';

@Component({
  selector: 'app-devolucao',
  imports: [FormsModule, DatePipe],
  templateUrl: './devolucao.html',
  styleUrl: './devolucao.css',
})
export class Devolucao {
  readonly locacoes = signal<LocacaoRegistro[]>([]);
  readonly hoje = this.formatarDataLocal(new Date());

  busca = '';
  mensagem = '';
  erro = '';
  carregando = true;
  processando = false;

  constructor(private readonly api: CadastroApiService) {
    afterNextRender(() => this.recarregar());
  }

  get emAberto(): LocacaoRegistro[] {
    const termo = this.busca.trim().toLocaleLowerCase('pt-BR');
    return this.locacoes()
      .filter((locacao) => locacao.dataDevolucao === null)
      .filter(
        (locacao) =>
          !termo ||
          [locacao.cliente.nome, locacao.item.numeroSerie, locacao.item.titulo.nome].some((valor) =>
            valor.toLocaleLowerCase('pt-BR').includes(termo),
          ),
      );
  }

  atrasada(locacao: LocacaoRegistro): boolean {
    return locacao.dataDevolucaoPrevista < this.hoje;
  }

  devolver(locacao: LocacaoRegistro): void {
    if (!confirm(`Confirmar a devolução de "${locacao.item.titulo.nome}" por ${locacao.cliente.nome}?`)) {
      return;
    }

    this.limparFeedback();
    this.processando = true;
    this.api.devolverLocacao(locacao.id).pipe(finalize(() => (this.processando = false))).subscribe({
      next: (devolvida) => {
        this.locacoes.update((lista) => lista.map((registro) => (registro.id === devolvida.id ? devolvida : registro)));
        const multa = devolvida.multa > 0
          ? ` Multa por atraso: ${devolvida.multa.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })}.`
          : ' Sem multa.';
        this.mensagem = `Devolução registrada.${multa}`;
      },
      error: (erro) => {
        this.erro = mensagemDaApi(erro, 'Não foi possível registrar a devolução. Tente novamente.');
      },
    });
  }

  recarregar(): void {
    this.limparFeedback();
    this.carregando = true;
    this.api.listarLocacoes().pipe(finalize(() => (this.carregando = false))).subscribe({
      next: (locacoes) => this.locacoes.set(locacoes),
      error: (erro) => {
        this.erro = mensagemDaApi(
          erro,
          'Não foi possível carregar as locações. Confirme se o backend está em execução.',
        );
      },
    });
  }

  private limparFeedback(): void {
    this.mensagem = '';
    this.erro = '';
  }

  private formatarDataLocal(data: Date): string {
    const ano = data.getFullYear();
    const mes = String(data.getMonth() + 1).padStart(2, '0');
    const dia = String(data.getDate()).padStart(2, '0');
    return `${ano}-${mes}-${dia}`;
  }
}
