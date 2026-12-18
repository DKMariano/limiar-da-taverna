import { Service, signal } from '@angular/core';

/** Perfis usados apenas para organizar a navegação demonstrativa da aplicação. */
export type TipoPerfil = 'ALUNO' | 'INSTRUTOR';

/**
 * Guarda o perfil ativo no navegador.
 * Não representa autenticação nem substitui autorização no back-end.
 */
@Service()
export class PerfilService {
  private readonly perfilSelecionado = signal<TipoPerfil>(this.lerPerfilSalvo());

  /** Perfil atual, disponível para leitura pelos componentes. */
  readonly perfilAtual = this.perfilSelecionado.asReadonly();

  /** Troca o perfil ativo e preserva a escolha neste navegador. */
  selecionar(perfil: TipoPerfil): void {
    this.perfilSelecionado.set(perfil);
    localStorage.setItem('perfilAtual', perfil);
  }

  /** Recupera o último perfil; na primeira utilização, começa como aluno. */
  private lerPerfilSalvo(): TipoPerfil {
    return localStorage.getItem('perfilAtual') === 'INSTRUTOR' ? 'INSTRUTOR' : 'ALUNO';
  }
}
