import { afterNextRender, Component, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { finalize } from 'rxjs';
import {
  CadastroApiService,
  ClienteRegistro,
  mensagemDaApi,
  TipoCliente,
} from '../../shared/cadastro-api.service';

@Component({
  selector: 'app-cliente',
  imports: [FormsModule],
  templateUrl: './cliente.html',
  styleUrl: './cliente.css',
})
export class Cliente {
  readonly clientes = signal<ClienteRegistro[]>([]);

  nome = '';
  telefone = '';
  tipo: TipoCliente = 'TITULAR';
  titularId: number | null = null;
  ativo = true;
  busca = '';
  editandoId: number | null = null;
  mensagem = '';
  erro = '';
  carregando = true;
  processando = false;

  constructor(private readonly api: CadastroApiService) {
    afterNextRender(() => this.recarregar());
  }

  get titulares(): ClienteRegistro[] {
    return this.clientes().filter(
      (cliente) => cliente.tipo === 'TITULAR' && cliente.id !== this.editandoId,
    );
  }

  get clientesFiltrados(): ClienteRegistro[] {
    const termo = this.busca.trim().toLocaleLowerCase('pt-BR');
    if (!termo) {
      return this.clientes();
    }
    return this.clientes().filter((cliente) =>
      [cliente.nome, cliente.telefone ?? '', cliente.tipo, cliente.titular?.nome ?? ''].some(
        (valor) => valor.toLocaleLowerCase('pt-BR').includes(termo),
      ),
    );
  }

  salvar(formulario: NgForm): void {
    this.limparFeedback();
    const nome = this.nome.trim();

    if (!nome) {
      this.erro = 'Informe o nome do cliente.';
      return;
    }
    if (this.tipo === 'DEPENDENTE' && this.titularId === null) {
      this.erro = 'Selecione o titular do dependente.';
      return;
    }

    const titularId = this.tipo === 'DEPENDENTE' ? this.titularId : null;
    const idEditado = this.editandoId;
    const requisicao = idEditado === null
      ? this.api.cadastrarCliente(nome, this.telefone.trim(), this.tipo, this.ativo, titularId)
      : this.api.atualizarCliente(idEditado, nome, this.telefone.trim(), this.tipo, this.ativo, titularId);

    this.processando = true;
    requisicao.pipe(finalize(() => (this.processando = false))).subscribe({
      next: (salvo) => {
        this.clientes.update((lista) =>
          idEditado === null
            ? [...lista, salvo]
            : lista.map((cliente) => (cliente.id === idEditado ? salvo : cliente)),
        );
        this.mensagem = idEditado === null
          ? 'Cliente cadastrado com sucesso.'
          : 'Cliente atualizado com sucesso.';
        this.resetarFormulario(formulario);
      },
      error: (erro) => {
        this.erro = mensagemDaApi(erro, 'Não foi possível salvar o cliente. Tente novamente.');
      },
    });
  }

  editar(cliente: ClienteRegistro): void {
    this.limparFeedback();
    this.editandoId = cliente.id;
    this.nome = cliente.nome;
    this.telefone = cliente.telefone ?? '';
    this.tipo = cliente.tipo;
    this.titularId = cliente.titular?.id ?? null;
    this.ativo = cliente.ativo;
  }

  excluir(cliente: ClienteRegistro): void {
    if (!confirm(`Deseja excluir o cliente "${cliente.nome}"?`)) {
      return;
    }

    this.limparFeedback();
    this.processando = true;
    this.api.excluirCliente(cliente.id).pipe(finalize(() => (this.processando = false))).subscribe({
      next: () => {
        this.clientes.update((lista) => lista.filter((registro) => registro.id !== cliente.id));
        if (this.editandoId === cliente.id) {
          this.limparCampos();
        }
        this.mensagem = 'Cliente excluído com sucesso.';
      },
      error: (erro) => {
        this.erro = mensagemDaApi(erro, 'Não foi possível excluir o cliente. Tente novamente.');
      },
    });
  }

  cancelar(formulario: NgForm): void {
    this.resetarFormulario(formulario);
    this.limparFeedback();
  }

  recarregar(): void {
    this.limparFeedback();
    this.carregando = true;
    this.api.listarClientes().pipe(finalize(() => (this.carregando = false))).subscribe({
      next: (clientes) => this.clientes.set(clientes),
      error: (erro) => {
        this.erro = mensagemDaApi(
          erro,
          'Não foi possível carregar os clientes. Confirme se o backend está em execução.',
        );
      },
    });
  }

  private resetarFormulario(formulario: NgForm): void {
    this.limparCampos();
    formulario.resetForm({ nome: '', telefone: '', tipo: 'TITULAR', titularId: null, ativo: true });
  }

  private limparCampos(): void {
    this.editandoId = null;
    this.nome = '';
    this.telefone = '';
    this.tipo = 'TITULAR';
    this.titularId = null;
    this.ativo = true;
  }

  private limparFeedback(): void {
    this.mensagem = '';
    this.erro = '';
  }
}
